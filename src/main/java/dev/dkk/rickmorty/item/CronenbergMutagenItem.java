package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import java.util.List;

/** A boss-only consumable that grants a powerful, unpredictable mutation. */
public class CronenbergMutagenItem extends Item {
    public CronenbergMutagenItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);

        String mutation;
        switch (world.random.nextInt(4)) {
            case 0 -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 20 * 75, 1));
                mutation = "Сверхсила";
            }
            case 1 -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 75, 2));
                mutation = "Гиперскорость";
            }
            case 2 -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 20 * 60, 1));
                mutation = "Плотная кожа";
            }
            default -> {
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 20 * 75, 2));
                mutation = "Ускоренный метаболизм";
            }
        }

        user.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 20 * 5, 0));
        user.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 20 * 8, 0));
        if (world instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(ParticleTypes.REVERSE_PORTAL, user.getX(), user.getY() + 1.0D,
                    user.getZ(), 45, 0.55D, 0.8D, 0.55D, 0.12D);
            serverWorld.spawnParticles(ParticleTypes.WITCH, user.getX(), user.getY() + 1.0D,
                    user.getZ(), 26, 0.45D, 0.65D, 0.45D, 0.05D);
        }
        user.playSound(ModSounds.RIFT_IMPLOSION, 0.9F, 1.3F);
        user.sendMessage(Text.literal("§aМутация: §f" + mutation + "§a. §7Побочные эффекты — часть эксперимента."), true);
        if (!user.getAbilities().creativeMode) stack.decrement(1);
        user.getItemCooldownManager().set(this, 20 * 3);
        return TypedActionResult.success(stack, false);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§7Лут с босса лаборатории Кроненберга"));
        tooltip.add(Text.literal("§7Случайная сильная мутация на 60–75 секунд"));
        tooltip.add(Text.literal("§8Вызывает тошноту и голод"));
    }
}
