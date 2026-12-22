package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.item.ModItems;

import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

/** Heavy bruiser with a close-range shockwave; the boss variant enters a parasite phase. */
public class CronenbergBruteEntity extends RiftHostileEntity {
    private int slamCooldown = 60;
    private boolean bossVariant;
    private boolean enraged;

    public CronenbergBruteEntity(EntityType<? extends CronenbergBruteEntity> type, World world) { super(type, world); }
    @Override public String getTextureName() { return bossVariant ? "pickle_rick" : "cronenberg_brute"; }
    @Override public float getRenderScale() { return bossVariant ? 1.78F : 1.48F; }
    @Override protected double getPursuitSpeed() { return bossVariant && enraged ? 1.08D : 0.82D; }

    public void setBossVariant(boolean value) {
        bossVariant = value;
        if (value && getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH) != null) {
            getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(260.0D);
            setHealth(260.0F);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld world)) return;
        if (slamCooldown > 0) slamCooldown--;
        LivingEntity target = getTarget();
        if (target == null || !target.isAlive()) return;

        if (bossVariant && !enraged && getHealth() <= getMaxHealth() * 0.5F) {
            enraged = true;
            if (getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED) != null) {
                getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.30D);
            }
            world.spawnParticles(ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 2.0D, getZ(),
                    28, 0.8D, 1.0D, 0.8D, 0.08D);
            for (int i = 0; i < 3; i++) {
                VoidLeechEntity leech = ModEntities.VOID_LEECH.create(world);
                if (leech == null) continue;
                leech.refreshPositionAndAngles(getX() + world.random.nextDouble() * 5.0D - 2.5D,
                        getY(), getZ() + world.random.nextDouble() * 5.0D - 2.5D, world.random.nextFloat() * 360.0F, 0.0F);
                leech.setTarget(target);
                world.spawnEntity(leech);
            }
        }

        double radius = bossVariant ? 5.8D : 3.8D;
        if (slamCooldown <= 0 && squaredDistanceTo(target) <= radius * radius) {
            slamCooldown = bossVariant ? 65 : 85;
            world.spawnParticles(ParticleTypes.EXPLOSION, getX(), getY() + 0.2D, getZ(),
                    1, 0.3D, 0.1D, 0.3D, 0.0D);
            world.spawnParticles(ParticleTypes.CRIT, getX(), getY() + 0.15D, getZ(),
                    bossVariant ? 36 : 20, radius * 0.45D, 0.12D, radius * 0.45D, 0.12D);
            world.playSound(null, getBlockPos(), ModSounds.RIFT_IMPLOSION,
                    SoundCategory.HOSTILE, bossVariant ? 1.2F : 0.85F, bossVariant ? 0.65F : 0.8F);
            Box area = getBoundingBox().expand(radius, 1.5D, radius);
            for (LivingEntity victim : world.getEntitiesByClass(LivingEntity.class, area,
                    living -> living != this && living.isAlive())) {
                if (victim.squaredDistanceTo(this) > radius * radius) continue;
                victim.damage(getDamageSources().mobAttack(this), bossVariant ? 9.0F : 5.0F);
                victim.takeKnockback(bossVariant ? 1.45D : 0.9D,
                        getX() - victim.getX(), getZ() - victim.getZ());
            }
        }
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        super.dropLoot(source, causedByPlayer);
        if (bossVariant) {
            dropStack(new ItemStack(ModItems.CRONENBERG_MUTAGEN, 1 + random.nextInt(2)));
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putBoolean("BossVariant", bossVariant);
        nbt.putBoolean("Enraged", enraged);
        nbt.putInt("SlamCooldown", slamCooldown);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        bossVariant = nbt.getBoolean("BossVariant");
        enraged = nbt.getBoolean("Enraged");
        slamCooldown = nbt.getInt("SlamCooldown");
    }
}
