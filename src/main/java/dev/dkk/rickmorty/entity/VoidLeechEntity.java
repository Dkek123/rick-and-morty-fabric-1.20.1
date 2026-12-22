package dev.dkk.rickmorty.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A small parasite that lunges, clings briefly and drains vitality on contact. */
public class VoidLeechEntity extends RiftHostileEntity {
    private int leapCooldown = 35;

    public VoidLeechEntity(EntityType<? extends VoidLeechEntity> type, World world) { super(type, world); }
    @Override public String getTextureName() { return "void_leech"; }
    @Override public float getRenderScale() { return 0.76F; }
    @Override protected double getPursuitSpeed() { return 1.42D; }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld world)) return;
        if (leapCooldown > 0) leapCooldown--;
        LivingEntity prey = getTarget();
        if (prey == null || !prey.isAlive() || leapCooldown > 0) return;
        double distance = squaredDistanceTo(prey);
        if (distance < 9.0D || distance > 100.0D) return;
        Vec3d direction = prey.getPos().subtract(getPos()).normalize();
        addVelocity(direction.x * 0.95D, 0.42D, direction.z * 0.95D);
        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 0.25D, getZ(),
                14, 0.25D, 0.2D, 0.25D, 0.05D);
        leapCooldown = 55;
    }

    @Override
    public boolean tryAttack(Entity target) {
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof LivingEntity living) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 20 * 4, 0));
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 20 * 2, 0));
            heal(2.0F);
            if (getWorld() instanceof ServerWorld world) {
                world.spawnParticles(ParticleTypes.DAMAGE_INDICATOR, living.getX(), living.getY() + 0.8D,
                        living.getZ(), 7, 0.25D, 0.3D, 0.25D, 0.02D);
            }
        }
        return hit;
    }
}
