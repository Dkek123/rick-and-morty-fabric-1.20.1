package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.item.ModItems;
import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

/** A tiny helper robot that follows its owner and periodically delivers butter. */
public class ButterRobotEntity extends PathAwareEntity {
    private UUID ownerUuid;
    private int lifetimeTicks;
    private int giftCooldown = 600;
    private int repathCooldown;

    public ButterRobotEntity(EntityType<? extends ButterRobotEntity> type, World world) { super(type, world); }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 12.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.65D);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.add(9, new LookAroundGoal(this));
    }

    public void setOwner(UUID owner) { ownerUuid = owner; }
    public boolean isOwnedBy(PlayerEntity player) { return ownerUuid != null && ownerUuid.equals(player.getUuid()); }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld world)) return;

        lifetimeTicks++;
        if (lifetimeTicks >= 2400) {
            world.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 0.3D, getZ(), 15, 0.25D, 0.3D, 0.25D, 0.02D);
            discard();
            return;
        }

        ServerPlayerEntity owner = ownerUuid == null ? null : world.getServer().getPlayerManager().getPlayer(ownerUuid);
        if (owner == null || !owner.isAlive() || owner.getWorld() != world) {
            getNavigation().stop();
            return;
        }

        if (repathCooldown > 0) repathCooldown--;
        double distance = squaredDistanceTo(owner);
        if (distance > 6.25D && (repathCooldown <= 0 || getNavigation().isIdle())) {
            getNavigation().startMovingTo(owner, 1.12D);
            repathCooldown = 16;
        } else if (distance <= 6.25D && getNavigation().isFollowingPath()) {
            getNavigation().stop();
        }

        if (--giftCooldown <= 0) {
            giftCooldown = 600;
            Vec3d side = owner.getRotationVec(1.0F).rotateY(1.5708F).multiply(0.65D);
            ItemEntity butter = new ItemEntity(world, owner.getX() + side.x, owner.getY() + 0.5D,
                    owner.getZ() + side.z, new ItemStack(ModItems.BUTTER));
            butter.setPickupDelay(8);
            world.spawnEntity(butter);
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, butter.getX(), butter.getY() + 0.2D,
                    butter.getZ(), 9, 0.2D, 0.25D, 0.2D, 0.02D);
            world.playSound(null, getBlockPos(), ModSounds.BUTTER_ROBOT, SoundCategory.NEUTRAL, 0.65F, 1.0F);
            owner.sendMessage(Text.literal("§6Butter Robot передал тебе масло. Применение: еда."), true);
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
        nbt.putInt("Lifetime", lifetimeTicks);
        nbt.putInt("GiftCooldown", giftCooldown);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
        lifetimeTicks = nbt.getInt("Lifetime");
        giftCooldown = nbt.contains("GiftCooldown") ? nbt.getInt("GiftCooldown") : 600;
    }
}
