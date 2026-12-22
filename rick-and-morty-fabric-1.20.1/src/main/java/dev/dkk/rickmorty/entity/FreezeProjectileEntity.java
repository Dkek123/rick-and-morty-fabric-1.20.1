package dev.dkk.rickmorty.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;

public class FreezeProjectileEntity extends SnowballEntity {
    public FreezeProjectileEntity(World world, LivingEntity owner) { super(world, owner); }

    @Override
    protected void onCollision(HitResult hitResult) {
        if (!getWorld().isClient && getWorld() instanceof ServerWorld world) {
            if (hitResult instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
                living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 4));
                living.setFrozenTicks(Math.max(living.getFrozenTicks(), 200));
            }
            BlockPos center = BlockPos.ofFloored(hitResult.getPos());
            for (BlockPos pos : BlockPos.iterate(center.add(-2, -1, -2), center.add(2, 1, 2))) {
                if (world.getBlockState(pos).isOf(Blocks.WATER)) world.setBlockState(pos, Blocks.ICE.getDefaultState(), 3);
            }
            world.spawnParticles(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 32, 0.55D, 0.55D, 0.55D, 0.025D);
        }
        super.onCollision(hitResult);
    }
}
