package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class PlumbusItem extends Item {
    public PlumbusItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 20 * 35, 1));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 35, 0));
            user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 20 * 12, 0));
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.WITCH, user.getX(), user.getY() + 1.0D, user.getZ(),
                        24, 0.55D, 0.75D, 0.55D, 0.04D);
                serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, user.getX(), user.getY() + 1.0D, user.getZ(),
                        12, 0.45D, 0.65D, 0.45D, 0.02D);
            }
            world.playSound(null, user.getBlockPos(), ModSounds.PLUMBUS_USE, SoundCategory.PLAYERS, 0.8F, 1.0F);
            user.sendMessage(Text.literal("§dПламбус настроил твои базовые параметры. Понятно? Никому не понятно."), true);
            user.getItemCooldownManager().set(this, 20 * 45);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
