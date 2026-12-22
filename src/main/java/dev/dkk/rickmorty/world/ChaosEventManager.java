package dev.dkk.rickmorty.world;

import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.entity.RiftHostileEntity;
import dev.dkk.rickmorty.sound.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import java.util.List;

/** Opt-in world events now use the mod's own rift creatures, not renamed vanilla mobs. */
public final class ChaosEventManager {
    public static final String ENABLED_TAG = "rick_and_morty_chaos_enabled";
    private static long ticks;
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

    private static void tick(MinecraftServer server) {
        ticks++;
        if (ticks % 1200L != 0L) return;
        List<ServerPlayerEntity> active = server.getPlayerManager().getPlayerList().stream()
                .filter(p -> p.getCommandTags().contains(ENABLED_TAG) && p.isAlive()).toList();
        if (active.isEmpty()) return;
        ServerPlayerEntity anchor = active.get(server.getOverworld().random.nextInt(active.size()));
        trigger(server, anchor);
    }

    private static void broadcast(MinecraftServer server, String message) {
        server.getPlayerManager().broadcast(Text.literal("§d[МУЛЬТИВСЕЛЕННАЯ] §f" + message), false);
    }

    private static void trigger(MinecraftServer server, ServerPlayerEntity p) {
        ServerWorld world = p.getServerWorld();
        switch (world.random.nextInt(8)) {
            case 0 -> citadelRaid(server, p, world);
            case 1 -> cronenbergBreach(server, p, world);
            case 2 -> portalStorm(server, p, world);
            case 3 -> schwiftyBroadcast(server, p, world);
            case 4 -> pickleRickIncident(server, p, world);
            case 5 -> treasureDrop(server, p, world);
            case 6 -> patrikCabbage(server, p, world);
            default -> secretCache(server, p, world);
        }
    }

    private static void citadelRaid(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "СОВЕТ РИКОВ ЗАМЕТИЛ ТЕБЯ. ОТРЯД ЗАЧИСТКИ ВЫШЕЛ НА ОХОТУ.");
        world.playSound(null, player.getBlockPos(), ModSounds.RICK_OH_SHIT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        spawn(world, player, ModEntities.RIFT_STALKER, "Охотник Совета Риков", 3);
        player.sendMessage(Text.literal("§cЦель: переживи охоту. С каждого охотника может выпасть Ядро Разлома."), false);
    }

    private static void cronenbergBreach(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "КРОНЕНБЕРГСКАЯ ЛАБОРАТОРИЯ ПРОРВАЛА КАРАНТИН. ОБРАЗЕЦ №09 НА СВОБОДЕ.");
        world.playSound(null, player.getBlockPos(), ModSounds.RICK_GOD_DAMN, SoundCategory.PLAYERS, 0.95F, 1.0F);
        spawn(world, player, ModEntities.CRONENBERG_BRUTE, "Образец №09", 1);
        spawn(world, player, ModEntities.VOID_LEECH, "Кроненбергский паразит", 4);
        player.sendMessage(Text.literal("§4Цель: уничтожь крупного образца и его паразитов."), false);
    }

    private static void portalStorm(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "РАЗЛОМНЫЙ ШТОРМ! НЕЧТО ИЗ ЦИТАДЕЛИ ПРОБИЛО СТЕНУ МЕЖДУ МИРАМИ.");
        world.playSound(null, player.getBlockPos(), ModSounds.RIFT_IMPLOSION, SoundCategory.PLAYERS, 0.9F, 0.8F);
        spawn(world, player, ModEntities.RIFT_STALKER, "Разломный охотник", 2);
        spawn(world, player, ModEntities.VOID_LEECH, "Пиявка пустоты", 5);
        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(),
                100, 4.0D, 2.0D, 4.0D, 0.12D);
        player.sendMessage(Text.literal("§5Цель: переживи волну существ из разлома."), false);
    }

    private static void schwiftyBroadcast(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "СЕГОДНЯ ВСЕ ДОЛЖНЫ БЫТЬ ШВИФТИ! ЭТО ПРАВИЛО МУЛЬТИВСЕЛЕННОЙ.");
        world.playSound(null, player.getBlockPos(), ModSounds.GET_SCHWIFTY, SoundCategory.RECORDS, 0.9F, 1.0F);
        world.spawnParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 1.0D, player.getZ(),
                90, 8.0D, 3.0D, 8.0D, 0.0D);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 20 * 20, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 20 * 20, 1));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.GLOWING, 20 * 20, 0));
        player.sendMessage(Text.literal("§eСобытие: 20 секунд танцпола. Включай музыку и выживай."), false);
    }

    private static void pickleRickIncident(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "ОГУРЧИК РИК ОБЪЯВИЛСЯ. ОН УЖЕ НЕНАВИДИТ ТЕБЯ.");
        world.playSound(null, player.getBlockPos(), ModSounds.PICKLE_RICK, SoundCategory.PLAYERS, 1.0F, 1.0F);
        RiftHostileEntity boss = spawnOne(world, player, ModEntities.CRONENBERG_BRUTE, "ОГУРЧИК РИК");
        if (boss != null && boss.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH) != null) {
            boss.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(220.0D);
            boss.setHealth(220.0F);
        }
        player.sendMessage(Text.literal("§cБОСС: ОГУРЧИК РИК. За победу выпадет Ядро Разлома."), false);
    }

    private static void treasureDrop(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "ИЗ СОСЕДНЕЙ РЕАЛЬНОСТИ СБРОСИЛИ КОНТРАБАНДУ. УСПЕЙ ПОДОБРАТЬ.");
        Item[] loot = {Items.ENDER_PEARL, Items.AMETHYST_SHARD, Items.DIAMOND, Items.EMERALD,
                Items.GOLD_INGOT, Items.GLOWSTONE_DUST, Items.NETHERITE_SCRAP};
        for (int i = 0; i < 12; i++) {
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
        world.playSound(null, player.getBlockPos(), ModSounds.RICK_WUBBA, SoundCategory.PLAYERS, 0.9F, 1.0F);
    }

    private static void patrikCabbage(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "ПАТРИК-КАПУСТОЧКА ВТОРГСЯ В РЕАЛЬНОСТЬ. НЕ СПРАШИВАЙ КАК.");
        world.playSound(null, player.getBlockPos(), ModSounds.MEME_PATRIK, SoundCategory.RECORDS, 1.0F, 1.0F);
        for (int i = 0; i < 16; i++) {
            ItemStack cabbage = new ItemStack(Items.SLIME_BALL);
            cabbage.setCustomName(Text.literal("§aПатрикова капусточка"));
            Vec3d pos = player.getPos().add(world.random.nextDouble() * 18.0D - 9.0D,
                    8.0D + world.random.nextDouble() * 5.0D,
                    world.random.nextDouble() * 18.0D - 9.0D);
            net.minecraft.entity.ItemEntity item = new net.minecraft.entity.ItemEntity(world, pos.x, pos.y, pos.z, cabbage);
            item.setVelocity(0.0D, -0.18D, 0.0D);
            world.spawnEntity(item);
        }
        world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 2.0D, player.getZ(),
                90, 8.0D, 3.0D, 8.0D, 0.06D);
    }

    private static void secretCache(MinecraftServer server, ServerPlayerEntity player, ServerWorld world) {
        broadcast(server, "СЕКРЕТНАЯ ПЕРЕДАЧА. ГДЕ ТАЙНИК? НЕ СКАЖУ.");
        world.playSound(null, player.getBlockPos(), ModSounds.MEME_NE_SAY, SoundCategory.PLAYERS, 1.0F, 1.0F);
        Item[] loot = {Items.GOLDEN_APPLE, Items.DIAMOND, Items.ENDER_PEARL, Items.EXPERIENCE_BOTTLE};
        for (int i = 0; i < 4; i++) {
            ItemStack stack = new ItemStack(loot[world.random.nextInt(loot.length)]);
            net.minecraft.entity.ItemEntity item = new net.minecraft.entity.ItemEntity(world,
                    player.getX() + world.random.nextDouble() * 4.0D - 2.0D,
                    player.getY() + 1.0D,
                    player.getZ() + world.random.nextDouble() * 4.0D - 2.0D, stack);
            world.spawnEntity(item);
        }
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
