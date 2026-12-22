package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.world.MegaSeedTracker;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.World;

public class MegaSeedItem extends Item {
    private static final FoodComponent FOOD = new FoodComponent.Builder().hunger(2).saturationModifier(0.2F).alwaysEdible().build();

    public MegaSeedItem(Settings settings) { super(settings.food(FOOD)); }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = super.finishUsing(stack, world, user);
        if (!world.isClient && user instanceof ServerPlayerEntity player) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 1200, 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 1200, 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 1200, 1));
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 1200, 1));
            MegaSeedTracker.schedule(player.getUuid());
        }
        return result;
    }
}
