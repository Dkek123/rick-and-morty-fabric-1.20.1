package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CableRemoteItem extends Item {
    public CableRemoteItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            world.playSound(null, user.getBlockPos(), ModSounds.CABLE_REMOTE, SoundCategory.PLAYERS, 0.9F, 1.0F);
            serverWorld.spawnParticles(ParticleTypes.PORTAL, user.getX(), user.getY() + 1.0D, user.getZ(),
                    36, 0.65D, 0.7D, 0.65D, 0.15D);

            switch (world.random.nextInt(5)) {
                case 0 -> {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 18, 1));
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 18, 1));
                    user.sendMessage(Text.literal("§a[МЕЖИЗМЕРНЫЙ КАБЕЛЬ] Реклама энергетика из измерения C-500!"), true);
                }
                case 1 -> {
                    net.minecraft.item.Item[] gifts = {Items.SLIME_BALL, Items.GLOW_BERRIES, Items.AMETHYST_SHARD,
                            Items.PRISMARINE_CRYSTALS, Items.ENDER_PEARL, Items.GLOW_INK_SAC};
                    ItemStack gift = new ItemStack(gifts[world.random.nextInt(gifts.length)], 1 + world.random.nextInt(2));
                    ItemEntity drop = new ItemEntity(world, user.getX(), user.getY() + 1.0D, user.getZ(), gift);
                    drop.setPickupDelay(10);
                    world.spawnEntity(drop);
                    user.sendMessage(Text.literal("§d[МЕЖИЗМЕРНЫЙ КАБЕЛЬ] Тебе прислали посылку из другой реальности."), true);
                }
                case 2 -> {
                    for (int i = 0; i < 2; i++) {
                        RabbitEntity rabbit = EntityType.RABBIT.create(world);
                        if (rabbit != null) {
                            rabbit.refreshPositionAndAngles(user.getX() + world.random.nextDouble() * 2.0D - 1.0D,
                                    user.getY(), user.getZ() + world.random.nextDouble() * 2.0D - 1.0D,
                                    world.random.nextFloat() * 360.0F, 0.0F);
                            world.spawnEntity(rabbit);
                        }
                    }
                    user.sendMessage(Text.literal("§e[МЕЖИЗМЕРНЫЙ КАБЕЛЬ] В эфире шоу про кроликов. Теперь это твои проблемы."), true);
                }
                case 3 -> {
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 50, 0));
                    user.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 20 * 5, 0));
                    user.sendMessage(Text.literal("§5[МЕЖИЗМЕРНЫЙ КАБЕЛЬ] Сигнал пошёл через очень странную антенну."), true);
                }
                default -> {
                    for (Entity entity : world.getOtherEntities(user, user.getBoundingBox().expand(5.0D),
                            candidate -> candidate instanceof net.minecraft.entity.LivingEntity && candidate.isAlive())) {
                        if (entity instanceof net.minecraft.entity.LivingEntity living) {
                            living.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 20 * 8, 0));
                        }
                    }
                    user.sendMessage(Text.literal("§b[МЕЖИЗМЕРНЫЙ КАБЕЛЬ] Все участники шоу получили контурную подсветку!"), true);
                }
            }
            user.getItemCooldownManager().set(this, 20 * 35);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
