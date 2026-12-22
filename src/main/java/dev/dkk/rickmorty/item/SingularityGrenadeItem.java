package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.client.item.TooltipContext;
import java.util.List;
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
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Collapses a small gravity well at the point the player is looking at. */
public class SingularityGrenadeItem extends Item {
    private static final double RANGE = 18.0D;
    private static final double RADIUS = 7.0D;

    public SingularityGrenadeItem(Settings settings) { super(settings); }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§7Стягивает существ к точке прицела"));
        tooltip.add(Text.literal("§7Гравитация действует даже сквозь стены"));
        tooltip.add(Text.literal("§8Перезарядка: 4 секунды"));
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);
        if (!(world instanceof ServerWorld serverWorld)) return TypedActionResult.pass(stack);

        HitResult hit = user.raycast(RANGE, 0.0F, false);
        Vec3d center = hit.getType() == HitResult.Type.MISS
                ? user.getCameraPosVec(1.0F).add(user.getRotationVec(1.0F).multiply(12.0D))
                : hit.getPos();

        Box area = new Box(center.x - RADIUS, center.y - RADIUS, center.z - RADIUS,
                center.x + RADIUS, center.y + RADIUS, center.z + RADIUS);
        int pulled = 0;
        for (Entity entity : world.getOtherEntities(user, area,
                candidate -> candidate instanceof LivingEntity && candidate.isAlive())) {
            LivingEntity living = (LivingEntity) entity;
            Vec3d delta = center.subtract(living.getPos());
            double distance = Math.max(0.35D, delta.length());
            if (distance > RADIUS) continue;
            Vec3d direction = delta.multiply(1.0D / distance);
            double strength = 1.65D * (1.0D - distance / (RADIUS + 1.0D));
            living.addVelocity(direction.x * strength, direction.y * strength + 0.10D, direction.z * strength);
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1, true, true));
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 100, 0, true, false));
            pulled++;
        }

        serverWorld.spawnParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z,
                110, 1.1D, 1.1D, 1.1D, 0.16D);
        serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z,
                42, 0.9D, 0.9D, 0.9D, 0.12D);
        serverWorld.spawnParticles(ParticleTypes.END_ROD, center.x, center.y, center.z,
                22, 0.45D, 0.45D, 0.45D, 0.06D);
        user.playSound(ModSounds.RIFT_IMPLOSION, 1.1F, 0.92F);
        user.sendMessage(Text.literal("§5Сингулярность схлопнулась. Затянуто целей: §f" + pulled), true);
        user.getItemCooldownManager().set(this, 20 * 4);
        return TypedActionResult.success(stack, false);
    }
}
