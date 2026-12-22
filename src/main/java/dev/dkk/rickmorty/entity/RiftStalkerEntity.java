package dev.dkk.rickmorty.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Ambush hunter: blinks behind its prey instead of walking in a straight line. */
public class RiftStalkerEntity extends RiftHostileEntity {
    private int blinkCooldown = 50;

    public RiftStalkerEntity(EntityType<? extends RiftStalkerEntity> type, World world) { super(type, world); }
    @Override public String getTextureName() { return "rift_stalker"; }
    @Override protected double getPursuitSpeed() { return 1.22D; }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld world)) return;
        if (blinkCooldown > 0) blinkCooldown--;
        LivingEntity prey = getTarget();
        if (prey == null || !prey.isAlive() || blinkCooldown > 0) return;
        double distance = squaredDistanceTo(prey);
        if (distance < 100.0D || distance > 625.0D) return;

        Direction behind = prey.getHorizontalFacing().getOpposite();
        BlockPos[] candidates = {
                prey.getBlockPos().offset(behind, 2),
                prey.getBlockPos().offset(behind.rotateYClockwise(), 2),
                prey.getBlockPos().offset(behind.rotateYCounterclockwise(), 2)
        };
        for (BlockPos feet : candidates) {
            BlockPos floor = feet.down();
            if (!world.getBlockState(floor).isSolidBlock(world, floor)
                    || !world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()
                    || !world.getBlockState(feet.up()).getCollisionShape(world, feet.up()).isEmpty()) continue;
            world.spawnParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 0.8D, getZ(),
                    20, 0.3D, 0.5D, 0.3D, 0.04D);
            refreshPositionAndAngles(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D,
                    prey.getYaw() + 180.0F, 0.0F);
            setTarget(prey);
            addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 50, 1));
            world.spawnParticles(ParticleTypes.PORTAL, getX(), getY() + 0.8D, getZ(),
                    28, 0.35D, 0.6D, 0.35D, 0.08D);
            blinkCooldown = 100;
            return;
        }
        blinkCooldown = 25;
    }
}
