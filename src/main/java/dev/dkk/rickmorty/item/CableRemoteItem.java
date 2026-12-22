package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.entity.CronenbergBruteEntity;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.entity.RiftHostileEntity;
import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import java.util.List;

/** A real channel surfer: sneak-right-click changes channels, right-click plays the selected show. */
public class CableRemoteItem extends Item {
    private static final String CHANNEL_KEY = "CableChannel";
    private static final String[] CHANNELS = {
            "Охота Совета Риков", "Кроненбергская кухня", "Питомник пустоты",
            "Get Schwifty Live", "Секретный эфир", "Патрик-Капусточка"
    };

    public CableRemoteItem(Settings settings) { super(settings); }

    private int getChannel(ItemStack stack) {
        return Math.floorMod(stack.getOrCreateNbt().getInt(CHANNEL_KEY), CHANNELS.length);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);
        if (!(world instanceof ServerWorld serverWorld)) return TypedActionResult.pass(stack);

        if (user.isSneaking()) {
            int channel = (getChannel(stack) + 1) % CHANNELS.length;
            stack.getOrCreateNbt().putInt(CHANNEL_KEY, channel);
            user.sendMessage(Text.literal("§dМЕЖПРОСТРАНСТВЕННЫЙ КАБЕЛЬ §7| §fКанал " + (channel + 1)
                    + ": §b" + CHANNELS[channel]), true);
            world.playSound(null, user.getBlockPos(), ModSounds.CABLE_REMOTE, SoundCategory.PLAYERS, 0.65F, 1.0F);
            user.getItemCooldownManager().set(this, 5);
            return TypedActionResult.success(stack, false);
        }

        int channel = getChannel(stack);
        switch (channel) {
            case 0 -> {
                user.sendMessage(Text.literal("§c[Канал 01] Совет Риков вышел на охоту. Беги!"), false);
                spawn(serverWorld, user, ModEntities.RIFT_STALKER, "Охотник Совета Риков", 2);
                world.playSound(null, user.getBlockPos(), ModSounds.RICK_OH_SHIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
            case 1 -> {
                user.sendMessage(Text.literal("§4[Канал 02] Прямая трансляция из лаборатории Кроненбергов."), false);
                spawn(serverWorld, user, ModEntities.CRONENBERG_BRUTE, "Образец №09", 1);
                spawn(serverWorld, user, ModEntities.VOID_LEECH, "Паразит из пробирки", 2);
                world.playSound(null, user.getBlockPos(), ModSounds.RICK_GOD_DAMN, SoundCategory.PLAYERS, 0.95F, 1.0F);
            }
            case 2 -> {
                user.sendMessage(Text.literal("§5[Канал 03] Документалка: почему не стоит кормить пустоту."), false);
                spawn(serverWorld, user, ModEntities.VOID_LEECH, "Пустотная пиявка", 4);
                serverWorld.spawnParticles(ParticleTypes.REVERSE_PORTAL, user.getX(), user.getY() + 1.0D,
                        user.getZ(), 70, 2.2D, 1.5D, 2.2D, 0.11D);
            }
            case 3 -> {
                user.sendMessage(Text.literal("§e[Канал 04] ВСЕ ДОЛЖНЫ БЫТЬ ШВИФТИ!"), false);
                world.playSound(null, user.getBlockPos(), ModSounds.GET_SCHWIFTY, SoundCategory.RECORDS, 0.9F, 1.0F);
                serverWorld.spawnParticles(ParticleTypes.NOTE, user.getX(), user.getY() + 1.0D,
                        user.getZ(), 70, 5.0D, 2.0D, 5.0D, 0.0D);
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 20, 1));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 20, 1));
                user.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 20 * 20, 0));
            }
            case 4 -> {
                user.sendMessage(Text.literal("§d[Канал 05] Секретная передача. Где тайник? Не скажу."), false);
                world.playSound(null, user.getBlockPos(), ModSounds.MEME_NE_SAY, SoundCategory.PLAYERS, 1.0F, 1.0F);
                dropGift(serverWorld, user, Items.GOLDEN_APPLE);
                dropGift(serverWorld, user, Items.DIAMOND);
                dropGift(serverWorld, user, Items.ENDER_PEARL);
            }
            default -> {
                user.sendMessage(Text.literal("§a[Канал 06] ПАТРИК-КАПУСТОЧКА!"), false);
                world.playSound(null, user.getBlockPos(), ModSounds.MEME_PATRIK, SoundCategory.PLAYERS, 1.0F, 1.0F);
                for (int i = 0; i < 10; i++) {
                    ItemStack cabbage = new ItemStack(Items.SLIME_BALL);
                    cabbage.setCustomName(Text.literal("§aПатрикова капусточка"));
                    Vec3d pos = user.getPos().add(world.random.nextDouble() * 12.0D - 6.0D, 7.0D,
                            world.random.nextDouble() * 12.0D - 6.0D);
                    ItemEntity drop = new ItemEntity(world, pos.x, pos.y, pos.z, cabbage);
                    drop.setVelocity(0.0D, -0.2D, 0.0D);
                    world.spawnEntity(drop);
                }
                serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, user.getX(), user.getY() + 1.0D,
                        user.getZ(), 50, 5.0D, 2.0D, 5.0D, 0.04D);
            }
        }

        if (channel == 5) user.getItemCooldownManager().set(this, 20 * 35);
        else user.getItemCooldownManager().set(this, 20 * 12);
        return TypedActionResult.success(stack, false);
    }

    private static void spawn(ServerWorld world, net.minecraft.entity.player.PlayerEntity owner,
                              net.minecraft.entity.EntityType<? extends RiftHostileEntity> type,
                              String name, int count) {
        for (int i = 0; i < count; i++) {
            RiftHostileEntity mob = type.create(world);
            if (mob == null) continue;
            int dx = world.random.nextInt(11) - 5;
            int dz = world.random.nextInt(11) - 5;
            BlockPos pos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, owner.getBlockPos().add(dx, 0, dz));
            mob.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    world.random.nextFloat() * 360.0F, 0.0F);
            mob.setCustomName(Text.literal(name));
            mob.setCustomNameVisible(true);
            mob.setPersistent();
            world.spawnEntity(mob);
        }
    }

    private static void dropGift(ServerWorld world, net.minecraft.entity.player.PlayerEntity owner, net.minecraft.item.Item item) {
        ItemEntity drop = new ItemEntity(world, owner.getX() + world.random.nextDouble() * 3.0D - 1.5D,
                owner.getY() + 1.2D, owner.getZ() + world.random.nextDouble() * 3.0D - 1.5D, new ItemStack(item));
        drop.setPickupDelay(10);
        world.spawnEntity(drop);
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        tooltip.add(Text.literal("§7Shift + ПКМ: переключить канал"));
        tooltip.add(Text.literal("§7ПКМ: запустить выбранное шоу"));
        tooltip.add(Text.literal("§dСейчас: " + CHANNELS[getChannel(stack)]));
    }
}
