package dev.dkk.rickmorty.network;

import dev.dkk.rickmorty.entity.MeeseeksEntity;
import dev.dkk.rickmorty.world.PortalData;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ModNetworking {
    public static final Identifier OPEN_PORTAL = new Identifier("rick_and_morty", "open_portal");
    public static final Identifier OPEN_PORTAL_SCREEN = new Identifier("rick_and_morty", "open_portal_screen");
    public static final Identifier SAVE_PORTAL = new Identifier("rick_and_morty", "save_portal");
    public static final Identifier SELECT_PORTAL = new Identifier("rick_and_morty", "select_portal");
    public static final Identifier DELETE_PORTAL = new Identifier("rick_and_morty", "delete_portal");
    public static final Identifier OPEN_MEESEEKS_SCREEN = new Identifier("rick_and_morty", "open_meeseeks_screen");
    public static final Identifier MEESEEKS_COMMAND = new Identifier("rick_and_morty", "meeseeks_command");
    public static final Identifier OPEN_GUIDEBOOK = new Identifier("rick_and_morty", "open_guidebook");
    public static final Identifier START_GLITCH = new Identifier("rick_and_morty", "start_glitch");

    private ModNetworking() {}

    public static void sendGlitch(ServerPlayerEntity player, int durationTicks, int style) {
        ServerPlayNetworking.send(player, START_GLITCH,
                PacketByteBufs.create().writeVarInt(Math.max(1, durationTicks)).writeVarInt(style));
    }

    private static void sendPortalScreen(ServerPlayerEntity player) {
        ServerPlayNetworking.send(player, OPEN_PORTAL_SCREEN, PortalData.get(player.getServer()).toPacket(player));
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(OPEN_PORTAL, (server, player, handler, buf, responseSender) ->
                server.execute(() -> sendPortalScreen(player)));

        ServerPlayNetworking.registerGlobalReceiver(SAVE_PORTAL, (server, player, handler, buf, responseSender) -> {
            String name = buf.readString(64);
            String dimension = buf.readString(128);
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            server.execute(() -> {
                Identifier dimensionId = Identifier.tryParse(dimension);
                if (dimensionId == null || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
                    player.sendMessage(net.minecraft.text.Text.literal("§cНекорректные координаты или измерение."), true);
                    sendPortalScreen(player);
                    return;
                }
                RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, dimensionId);
                ServerWorld destination = server.getWorld(key);
                if (destination == null || y < destination.getBottomY() || y > destination.getTopY() - 2
                        || !destination.getWorldBorder().contains(BlockPos.ofFloored(x, y, z))) {
                    player.sendMessage(net.minecraft.text.Text.literal("§cТакого измерения нет или координаты вне допустимой области."), true);
                    sendPortalScreen(player);
                    return;
                }
                PortalData.get(server).addCoordinates(player, name, dimensionId.toString(), x, y, z);
                player.sendMessage(net.minecraft.text.Text.literal("§aТочка сохранена. Выбери её и стреляй из портальной пушки."), true);
                sendPortalScreen(player);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(SELECT_PORTAL, (server, player, handler, buf, responseSender) -> {
            int index = buf.readVarInt();
            server.execute(() -> {
                PortalData.get(server).select(player.getUuid(), index);
                sendPortalScreen(player);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(DELETE_PORTAL, (server, player, handler, buf, responseSender) -> {
            int index = buf.readVarInt();
            server.execute(() -> {
                PortalData.get(server).delete(player.getUuid(), index);
                sendPortalScreen(player);
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(MEESEEKS_COMMAND, (server, player, handler, buf, responseSender) -> {
            int entityId = buf.readVarInt();
            int command = buf.readVarInt();
            server.execute(() -> {
                if (player.getWorld().getEntityById(entityId) instanceof MeeseeksEntity meeseeks
                        && meeseeks.isAlive() && meeseeks.isOwnedBy(player)
                        && player.squaredDistanceTo(meeseeks) <= 64.0D) {
                    MeeseeksEntity.Task[] tasks = {
                            MeeseeksEntity.Task.WOOD,
                            MeeseeksEntity.Task.HARVEST,
                            MeeseeksEntity.Task.GUARD,
                            MeeseeksEntity.Task.ITEMS,
                            MeeseeksEntity.Task.ORE,
                            MeeseeksEntity.Task.TUNNEL,
                            MeeseeksEntity.Task.FOLLOW,
                            MeeseeksEntity.Task.FOOD,
                            MeeseeksEntity.Task.HEAL,
                            MeeseeksEntity.Task.DANCE
                    };
                    if (command >= 0 && command < tasks.length) meeseeks.setTask(tasks[command]);
                }
            });
        });
    }
}
