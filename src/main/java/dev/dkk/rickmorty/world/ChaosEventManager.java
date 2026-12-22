package dev.dkk.rickmorty.world;

import dev.dkk.rickmorty.entity.CronenbergBruteEntity;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.entity.RiftHostileEntity;
import dev.dkk.rickmorty.entity.VoidLeechEntity;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.sound.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Opt-in world events with weighted rarity and short, readable set pieces. */
public final class ChaosEventManager {
    public static final String ENABLED_TAG = "rick_and_morty_chaos_enabled";
    private static long ticks;
    private static final Map<UUID, Integer> SCHWIFTY_LOOPS = new HashMap<>();

    private ChaosEventManager() {}

    public static boolean toggle(net.minecraft.entity.player.PlayerEntity player) {
        if (player.getCommandTags().contains(ENABLED_TAG)) {
            player.getCommandTags().remove(ENABLED_TAG);
            return false;
        }
        player.addCommandTag(ENABLED_TAG);
        return true;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(ChaosEventManager::tick);
    }

    /** Plays the full 29.5-second broadcast once; the visual dance event lasts 30 seconds. */
    public static void startSchwiftyLoop(ServerPlayerEntity player) {
        if (SCHWIFTY_LOOPS.containsKey(player.getUuid())) {
            player.sendMessage(Text.literal("§eШвифти уже идёт. Не переключай волну!"), true);
            return;
        }
        SCHWIFTY_LOOPS.put(player.getUuid(), 0);
        player.playSound(ModSounds.GET_SCHWIFTY, 1.2F, 1.0F);
    }

    private static void tick(MinecraftServer server) {
        ticks++;
        tickSchwiftyLoops(server);
        if (ticks % 1200L != 0L) return;

        List<ServerPlayerEntity> active = server.getPlayerManager().getPlayerList().stream()
                .filter(p -> p.getCommandTags().contains(ENABLED_TAG) && p.isAlive()).toList();
        if (active.isEmpty()) return;
        ServerPlayerEntity anchor = active.get(server.getOverworld().random.nextInt(active.size()));
        trigger(server, anchor);
    }

    private static void tickSchwiftyLoops(MinecraftServer server) {
        Iterator<Map.Entry<UUID, Integer>> iterator = SCHWIFTY_LOOPS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Integer> entry = iterator.next();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player == null || !player.isAlive()) {
                iterator.remove();
                continue;
            }
            int age = entry.getValue() + 1;
            ServerWorld world = player.getServerWorld();
            if (age % 10 == 0) {
                world.spawnParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 1.0D,
                        player.getZ(), 8, 0.65D, 0.8D, 0.65D, 0.0D);
                world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 0.8D,
                        player.getZ(), 2, 0.35D, 0.5D, 0.35D, 0.0D);
            }
            if (age >= 600) iterator.remove();
            else entry.setValue(age);
        }
    }

    private static void broadcast(MinecraftServer server, String message) {
        server.getPlayerManager().broadcast(Text.literal("§d[МУЛЬТИВСЕЛЕННАЯ] §f" + message), false);
    }

    private static void trigger(MinecraftServer server, ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        int roll = world.random.nextInt(100);
        if (roll < 24) citadelRaid(server, player, world);
        else if (roll < 44) cronenbergBreach(server, player, world);
        else if (roll < 63) portalStorm(server, player, world);
        else if (roll < 76) schwiftyBroadcast(server, player, world);
        else if (roll < 88) pickleRickIncident(server, player, world);
        else if (roll < 95) treasureDrop(server, player, world);
        else if (roll < 98) patrikCabbage(server, player, world);
        else secretCache(server, player, world);
    }

    private static void citadelRaid(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "СОВЕТ РИКОВ ЗАМЕТИЛ ТЕБЯ. ОТРЯД ЗАЧИСТКИ ВЫШЕЛ НА ОХОТУ.");
        player.playSound(ModSounds.RICK_OH_SHIT, 1.15F, 1.0F);
        spawn(world, player, ModEntities.RIFT_STALKER, "Охотник Совета Риков", 3);
        ModNetworking.sendGlitch(player, 220, 2);
        player.sendMessage(Text.literal("§cЦель: переживи охоту. Они умеют исчезать и появляться за спиной."), false);
    }

    private static void cronenbergBreach(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "КРОНЕНБЕРГСКАЯ ЛАБОРАТОРИЯ ПРОРВАЛА КАРАНТИН. ОБРАЗЕЦ №09 НА СВОБОДЕ.");
        player.playSound(ModSounds.RICK_GOD_DAMN, 1.1F, 0.9F);
        RiftDungeonGenerator.spawnCronenbergLab(world, player);
        ModNetworking.sendGlitch(player, 300, 3);
    }

    private static void portalStorm(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "РАЗЛОМНЫЙ ШТОРМ! НЕЧТО ИЗ ЦИТАДЕЛИ ПРОБИЛО СТЕНУ МЕЖДУ МИРАМИ.");
        player.playSound(ModSounds.RIFT_IMPLOSION, 1.0F, 0.8F);
        spawn(world, player, ModEntities.RIFT_STALKER, "Разломный охотник", 2);
        spawn(world, player, ModEntities.VOID_LEECH, "Пиявка пустоты", 3);
        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(),
                100, 4.0D, 2.0D, 4.0D, 0.12D);
        ModNetworking.sendGlitch(player, 260, 0);
        player.sendMessage(Text.literal("§5Цель: переживи волну существ из разлома."), false);
    }

    private static void schwiftyBroadcast(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "СЕГОДНЯ ВСЕ ДОЛЖНЫ БЫТЬ ШВИФТИ! ЭТО ПРАВИЛО МУЛЬТИВСЕЛЕННОЙ.");
        startSchwiftyLoop(player);
        world.spawnParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 1.0D, player.getZ(),
                90, 8.0D, 3.0D, 8.0D, 0.0D);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 30, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 32, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 20 * 32, 0));
        ModNetworking.sendGlitch(player, 600, 1);
        player.sendMessage(Text.literal("§eСобытие: 30 секунд танцпола. Полная песня играет один раз."), false);
    }

    private static void pickleRickIncident(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "ОГУРЧИК РИК ОБЪЯВИЛСЯ. ОН УЖЕ НЕНАВИДИТ ТЕБЯ.");
        player.playSound(ModSounds.PICKLE_RICK, 1.2F, 1.0F);
        RiftHostileEntity entity = spawnOne(world, player, ModEntities.CRONENBERG_BRUTE, "ОГУРЧИК РИК");
        if (entity instanceof CronenbergBruteEntity boss) boss.setBossVariant(true);
        if (entity != null) {
            entity.setTarget(player);
            ModNetworking.sendGlitch(player, 260, 2);
            player.sendMessage(Text.literal("§cБОСС: ОГУРЧИК РИК. На половине здоровья он выпустит паразитов."), false);
        }
    }

    private static void treasureDrop(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "ИЗ СОСЕДНЕЙ РЕАЛЬНОСТИ СБРОСИЛИ КОНТРАБАНДУ. УСПЕЙ ПОДОБРАТЬ.");
        Item[] loot = {Items.ENDER_PEARL, Items.AMETHYST_SHARD, Items.DIAMOND, Items.EMERALD,
                Items.GOLD_INGOT, Items.GLOWSTONE_DUST, Items.NETHERITE_SCRAP};
        for (int i = 0; i < 10; i++) {
            ItemStack stack = new ItemStack(loot[world.random.nextInt(loot.length)], 1 + world.random.nextInt(2));
            Vec3d pos = player.getPos().add(world.random.nextDouble() * 12.0D - 6.0D, 10.0D,
                    world.random.nextDouble() * 12.0D - 6.0D);
            net.minecraft.entity.ItemEntity item = new net.minecraft.entity.ItemEntity(world, pos.x, pos.y, pos.z, stack);
            item.setVelocity(world.random.nextDouble() * 0.12D - 0.06D, -0.25D,
                    world.random.nextDouble() * 0.12D - 0.06D);
            world.spawnEntity(item);
        }
        world.spawnParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 8.0D, player.getZ(),
                70, 5.0D, 2.0D, 5.0D, 0.04D);
        player.playSound(ModSounds.RICK_WUBBA, 1.05F, 1.0F);
    }

    private static void patrikCabbage(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "ПЕТРИК И КАПУСТОЧКА. НЕ ВСЯКАЯ ЛЮБОВЬ ВЗАИМНА.");
        RiftDungeonGenerator.spawnPatrickRabbit(world, player);
    }

    private static void secretCache(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "СЕКРЕТНАЯ ПЕРЕДАЧА. ГДЕ ТАЙНИК? НЕ СКАЖУ.");
        player.playSound(ModSounds.MEME_NE_SAY, 1.15F, 1.0F);
        RiftDungeonGenerator.spawnHiddenCache(world, player);
        ModNetworking.sendGlitch(player, 180, 3);
    }

    private static void spawn(ServerWorld world, ServerPlayerEntity owner,
                              EntityType<? extends RiftHostileEntity> type, String name, int count) {
        for (int i = 0; i < count; i++) spawnOne(world, owner, type, name);
    }

    private static RiftHostileEntity spawnOne(ServerWorld world, ServerPlayerEntity owner,
                                               EntityType<? extends RiftHostileEntity> type, String name) {
        RiftHostileEntity mob = type.create(world);
        if (mob == null) return null;
        int dx = world.random.nextInt(13) - 6;
        int dz = world.random.nextInt(13) - 6;
        BlockPos ground = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, owner.getBlockPos().add(dx, 0, dz));
        mob.refreshPositionAndAngles(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D,
                world.random.nextFloat() * 360.0F, 0.0F);
        mob.setCustomName(Text.literal(name));
        mob.setCustomNameVisible(true);
        mob.setPersistent();
        world.spawnEntity(mob);
        return mob;
    }
}
