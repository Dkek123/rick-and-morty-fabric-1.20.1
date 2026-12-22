package dev.dkk.rickmorty.world;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

public final class MegaSeedTracker {
    private static final Map<UUID, Long> END_TIMES = new HashMap<>();
    private static long ticks;
    private MegaSeedTracker() {}

    public static void schedule(UUID player) { END_TIMES.put(player, ticks + 1200L); }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(MegaSeedTracker::tick);
    }

    private static void tick(MinecraftServer server) {
        ticks++;
        Iterator<Map.Entry<UUID, Long>> iterator = END_TIMES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, Long> entry = iterator.next();
            if (ticks < entry.getValue()) continue;
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());
            if (player != null) {
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 600, 0));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 600, 1));
                player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 600, 0));
                player.sendMessage(net.minecraft.text.Text.literal("§cПобочный эффект Мегасемени закончился не очень хорошо..."), true);
                iterator.remove();
            }
        }
    }
}
