package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Optional;

/** A raycast-based cryogenic beam rather than a thrown projectile. */
public class FreezeRayItem extends Item {
    private static final double RANGE = 24.0D;

    public FreezeRayItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            Vec3d start = user.getCameraPosVec(1.0F);
            Vec3d direction = user.getRotationVec(1.0F).normalize();
            Vec3d end = start.add(direction.multiply(RANGE));

            HitResult blockHit = user.raycast(RANGE, 0.0F, true);
            if (blockHit.getType() != HitResult.Type.MISS) end = blockHit.getPos();

            LivingEntity target = null;
            Vec3d targetHit = null;
            double closest = start.squaredDistanceTo(end);
            Box search = user.getBoundingBox().stretch(direction.multiply(RANGE)).expand(1.0D);
            for (Entity entity : world.getOtherEntities(user, search,
                    candidate -> candidate instanceof LivingEntity && candidate.isAlive())) {
                Optional<Vec3d> intersection = entity.getBoundingBox().expand(0.25D).raycast(start, end);
                if (intersection.isEmpty()) continue;
                double distance = start.squaredDistanceTo(intersection.get());
                if (distance < closest) {
                    closest = distance;
                    target = (LivingEntity) entity;
                    targetHit = intersection.get();
                }
            }

            if (target != null) {
                end = targetHit;
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 4));
                target.setFrozenTicks(Math.max(target.getFrozenTicks(), 200));
                serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE, end.x, end.y, end.z,
                        42, 0.45D, 0.45D, 0.45D, 0.035D);
                serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z,
                        12, 0.3D, 0.3D, 0.3D, 0.02D);
            }

            // A continuous particle line makes the weapon read as an energy beam in motion.
            Vec3d beam = end.subtract(start);
            double length = beam.length();
            Vec3d unit = length < 0.001D ? direction : beam.multiply(1.0D / length);
            for (double travelled = 0.10D; travelled < length; travelled += 0.22D) {
                Vec3d point = start.add(unit.multiply(travelled));
                serverWorld.spawnParticles(ParticleTypes.END_ROD, point.x, point.y, point.z,
                        1, 0.012D, 0.012D, 0.012D, 0.0D);
                serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE, point.x, point.y, point.z,
                        2, 0.025D, 0.025D, 0.025D, 0.004D);
                if (((int) (travelled * 10)) % 7 == 0) {
                    serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME, point.x, point.y, point.z,
                            1, 0.012D, 0.012D, 0.012D, 0.0D);
                }
            }

            BlockPos center = BlockPos.ofFloored(end);
            for (BlockPos pos : BlockPos.iterate(center.add(-2, -1, -2), center.add(2, 1, 2))) {
                if (world.getBlockState(pos).isOf(Blocks.WATER)) {
                    world.setBlockState(pos, Blocks.ICE.getDefaultState(), 3);
                }
            }
            serverWorld.spawnParticles(ParticleTypes.CLOUD, end.x, end.y, end.z,
                    12, 0.25D, 0.25D, 0.25D, 0.015D);
            world.playSound(null, user.getBlockPos(), ModSounds.FREEZE_BEAM, SoundCategory.PLAYERS, 0.9F, 1.0F);
            user.getItemCooldownManager().set(this, 24);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
