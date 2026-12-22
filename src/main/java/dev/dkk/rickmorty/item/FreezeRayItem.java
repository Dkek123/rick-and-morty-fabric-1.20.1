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
import net.minecraft.util.UseAction;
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

/** Continuous cryogenic beam: hold right mouse button, then the emitter overheats. */
public class FreezeRayItem extends Item {
    private static final double RANGE = 24.0D;
    private static final int MAX_FIRE_TICKS = 80;
    private static final int OVERHEAT_TICKS = 40;

    public FreezeRayItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        user.setCurrentHand(hand);
        if (!world.isClient) user.playSound(ModSounds.FREEZE_BEAM, 0.9F, 1.0F);
        return TypedActionResult.consume(stack);
    }

    @Override public int getMaxUseTime(ItemStack stack) { return MAX_FIRE_TICKS; }
    @Override public UseAction getUseAction(ItemStack stack) { return UseAction.SPYGLASS; }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (world.isClient || !(world instanceof ServerWorld serverWorld)
                || !(user instanceof PlayerEntity player)) return;

        Vec3d start = player.getCameraPosVec(1.0F);
        Vec3d direction = player.getRotationVec(1.0F).normalize();
        Vec3d end = start.add(direction.multiply(RANGE));
        HitResult blockHit = player.raycast(RANGE, 0.0F, true);
        if (blockHit.getType() != HitResult.Type.MISS) end = blockHit.getPos();

        LivingEntity target = null;
        Vec3d targetHit = null;
        double closest = start.squaredDistanceTo(end);
        Box search = player.getBoundingBox().stretch(direction.multiply(RANGE)).expand(1.0D);
        for (Entity entity : world.getOtherEntities(player, search,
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
            if (remainingUseTicks % 4 == 0) {
                target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 200, 4, true, true));
                target.setFrozenTicks(Math.max(target.getFrozenTicks(), 200));
            }
        }

        Vec3d beam = end.subtract(start);
        double length = beam.length();
        Vec3d unit = length < 0.001D ? direction : beam.multiply(1.0D / length);
        if (remainingUseTicks % 2 == 0) {
            for (double travelled = 0.15D; travelled < length; travelled += 0.42D) {
                Vec3d point = start.add(unit.multiply(travelled));
                serverWorld.spawnParticles(ParticleTypes.END_ROD, point.x, point.y, point.z,
                        1, 0.008D, 0.008D, 0.008D, 0.0D);
                serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE, point.x, point.y, point.z,
                        1, 0.025D, 0.025D, 0.025D, 0.006D);
            }
            serverWorld.spawnParticles(ParticleTypes.SNOWFLAKE, end.x, end.y, end.z,
                    5, 0.12D, 0.12D, 0.12D, 0.02D);
        }

        // The beam freezes only the block it actually strikes; no splash radius.
        if (blockHit.getType() == HitResult.Type.BLOCK && remainingUseTicks % 4 == 0) {
            BlockPos hitPos = BlockPos.ofFloored(blockHit.getPos());
            if (world.getBlockState(hitPos).isOf(Blocks.WATER)) {
                world.setBlockState(hitPos, Blocks.ICE.getDefaultState(), 3);
            }
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (user instanceof PlayerEntity player) player.getItemCooldownManager().set(this, OVERHEAT_TICKS);
        return stack;
    }

    @Override
    public void onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (user instanceof PlayerEntity player) player.getItemCooldownManager().set(this, 40);
    }
}
