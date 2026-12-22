package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.entity.RiftHostileEntity;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.sound.ModSounds;
import dev.dkk.rickmorty.world.ChaosEventManager;
import dev.dkk.rickmorty.world.RiftDungeonGenerator;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import java.util.List;

/** A deliberately unstable interdimensional TV remote with real event scenes. */
public class CableRemoteItem extends Item {
    private static final String CHANNEL_KEY = "CableChannel";
    private static final String[] CHANNELS = {
            "Охота Совета Риков", "Лаборатория Кроненберга", "Питомник пустоты",
            "Get Schwifty Live", "Где тайник?", "Петрик и капусточка"
    };

    public CableRemoteItem(Settings settings) { super(settings); }

    private int getChannel(ItemStack stack) {
        return Math.floorMod(stack.getOrCreateNbt().getInt(CHANNEL_KEY), CHANNELS.length);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, net.minecraft.entity.player.PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);
        if (!(world instanceof ServerWorld serverWorld) || !(user instanceof ServerPlayerEntity player)) {
            return TypedActionResult.pass(stack);
        }

        if (user.isSneaking()) {
            int channel = (getChannel(stack) + 1) % CHANNELS.length;
            stack.getOrCreateNbt().putInt(CHANNEL_KEY, channel);
            player.sendMessage(Text.literal("§dМЕЖПРОСТРАНСТВЕННЫЙ КАБЕЛЬ §7| §fКанал "
                    + (channel + 1) + ": §b" + CHANNELS[channel]), true);
            player.playSound(ModSounds.CABLE_REMOTE, 0.8F, 1.0F);
            player.getItemCooldownManager().set(this, 20);
            return TypedActionResult.success(stack, false);
        }

        int channel = getChannel(stack);
        switch (channel) {
            case 0 -> {
                player.sendMessage(Text.literal("§c[Канал 01] Совет Риков вычислил твою реальность. БЕГИ."), false);
                spawn(serverWorld, player, ModEntities.RIFT_STALKER, "Охотник Совета", 2);
                player.playSound(ModSounds.RICK_OH_SHIT, 1.15F, 1.0F);
                ModNetworking.sendGlitch(player, 240, 2);
                serverWorld.spawnParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0D,
                        player.getZ(), 42, 1.6D, 1.0D, 1.6D, 0.08D);
            }
            case 1 -> {
                player.sendMessage(Text.literal("§4[Канал 02] Прямая трансляция из лаборатории. Не трогай красные кнопки."), false);
                RiftDungeonGenerator.spawnCronenbergLab(serverWorld, player);
                player.playSound(ModSounds.RICK_GOD_DAMN, 1.15F, 0.95F);
                ModNetworking.sendGlitch(player, 360, 3);
            }
            case 2 -> {
                player.sendMessage(Text.literal("§5[Канал 03] Питомник пустоты. Они уже услышали тебя."), false);
                spawn(serverWorld, player, ModEntities.VOID_LEECH, "Паразит из эфира", 2);
                serverWorld.spawnParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0D,
                        player.getZ(), 90, 2.0D, 1.5D, 2.0D, 0.12D);
                ModNetworking.sendGlitch(player, 300, 0);
            }
            case 3 -> {
                player.sendMessage(Text.literal("§e[Канал 04] ВСЕ ДОЛЖНЫ БЫТЬ ШВИФТИ! Танцпол открыт."), false);
                ChaosEventManager.startSchwiftyLoop(player);
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 32, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 32, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 20 * 32, 0));
                ModNetworking.sendGlitch(player, 640, 1);
            }
            case 4 -> {
                player.sendMessage(Text.literal("§d[Канал 05] Где тайник? Не скажу. Но эфир оставил координатную помеху."), false);
                player.playSound(ModSounds.MEME_NE_SAY, 1.15F, 1.0F);
                RiftDungeonGenerator.spawnHiddenCache(serverWorld, player);
                ModNetworking.sendGlitch(player, 180, 3);
            }
            default -> {
                player.sendMessage(Text.literal("§a[Канал 06] Петрик… капусточка…"), false);
                RiftDungeonGenerator.spawnPatrickRabbit(serverWorld, player);
                ModNetworking.sendGlitch(player, 100, 2);
            }
        }

        player.getItemCooldownManager().set(this, 20 * 4);
        return TypedActionResult.success(stack, false);
    }

    private static void spawn(ServerWorld world, ServerPlayerEntity owner,
                              EntityType<? extends RiftHostileEntity> type, String name, int count) {
        for (int i = 0; i < count; i++) {
            RiftHostileEntity mob = type.create(world);
            if (mob == null) continue;
            int dx = world.random.nextInt(13) - 6;
            int dz = world.random.nextInt(13) - 6;
            BlockPos pos = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, owner.getBlockPos().add(dx, 0, dz));
            mob.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                    world.random.nextFloat() * 360.0F, 0.0F);
            mob.setCustomName(Text.literal(name));
            mob.setCustomNameVisible(true);
            mob.setPersistent();
            world.spawnEntity(mob);
        }
    }

    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        tooltip.add(Text.literal("§7Shift + ПКМ: переключить канал"));
        tooltip.add(Text.literal("§7ПКМ: запустить сцену"));
        tooltip.add(Text.literal("§dСейчас: " + CHANNELS[getChannel(stack)]));
    }
}
