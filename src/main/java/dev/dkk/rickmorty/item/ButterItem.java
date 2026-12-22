package dev.dkk.rickmorty.item;

import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import dev.dkk.rickmorty.effect.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import java.util.List;
import net.minecraft.client.item.TooltipContext;

public class ButterItem extends Item {
    public ButterItem(Settings settings) { super(settings.food(new FoodComponent.Builder().hunger(3).saturationModifier(0.45F).build())); }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity target, Hand hand) {
        World world = user.getWorld();
        if (!world.isClient) {
            target.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.BUTTER_SLIP, 20 * 8, 0));
            target.addVelocity(-user.getRotationVec(1.0F).x * 0.28D, 0.10D,
                    -user.getRotationVec(1.0F).z * 0.28D);
            target.playSound(SoundEvents.BLOCK_SLIME_BLOCK_PLACE, 0.9F, 1.15F);
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.4D, target.getZ(),
                        12, 0.25D, 0.25D, 0.25D, 0.02D);
                serverWorld.spawnParticles(ParticleTypes.DRIPPING_WATER, target.getX(), target.getY() + 0.8D, target.getZ(),
                        8, 0.25D, 0.25D, 0.25D, 0.0D);
            }
            if (!user.getAbilities().creativeMode) stack.decrement(1);
            user.sendMessage(Text.literal("§6Цель покрыта маслом. Теперь её заносит на поворотах!"), true);
        }
        return ActionResult.success(world.isClient);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<net.minecraft.text.Text> tooltip, TooltipContext context) {
        tooltip.add(Text.literal("§7ПКМ по существу: 8 секунд масляного скольжения"));
    }
}
