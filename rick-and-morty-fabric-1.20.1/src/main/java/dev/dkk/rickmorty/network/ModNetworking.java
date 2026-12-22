package dev.dkk.rickmorty.network;

import dev.dkk.rickmorty.entity.MeeseeksEntity;
import dev.dkk.rickmorty.world.PortalData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.util.Identifier;

public final class ModNetworking {
    public static final Identifier OPEN_PORTAL = new Identifier("rick_and_morty", "open_portal");
    public static final Identifier OPEN_PORTAL_SCREEN = new Identifier("rick_and_morty", "open_portal_screen");
    public static final Identifier SAVE_PORTAL = new Identifier("rick_and_morty", "save_portal");
    public static final Identifier SELECT_PORTAL = new Identifier("rick_and_morty", "select_portal");
    public static final Identifier DELETE_PORTAL = new Identifier("rick_and_morty", "delete_portal");
    public static final Identifier OPEN_MEESEEKS_SCREEN = new Identifier("rick_and_morty", "open_meeseeks_screen");
    public static final Identifier MEESEEKS_COMMAND = new Identifier("rick_and_morty", "meeseeks_command");

    private ModNetworking() {}

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(OPEN_PORTAL, (server, player, handler, buf, responseSender) ->
                server.execute(() -> ServerPlayNetworking.send(player, OPEN_PORTAL_SCREEN, PortalData.get(server).toPacket(player.getUuid()))));

        ServerPlayNetworking.registerGlobalReceiver(SAVE_PORTAL, (server, player, handler, buf, responseSender) -> {
            String name = buf.readString(64);
            server.execute(() -> {
                PortalData data = PortalData.get(server);
                data.add(player, name);
                ServerPlayNetworking.send(player, OPEN_PORTAL_SCREEN, data.toPacket(player.getUuid()));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(SELECT_PORTAL, (server, player, handler, buf, responseSender) -> {
            int index = buf.readVarInt();
            server.execute(() -> {
                PortalData data = PortalData.get(server);
                data.select(player.getUuid(), index);
                ServerPlayNetworking.send(player, OPEN_PORTAL_SCREEN, data.toPacket(player.getUuid()));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(DELETE_PORTAL, (server, player, handler, buf, responseSender) -> {
            int index = buf.readVarInt();
            server.execute(() -> {
                PortalData data = PortalData.get(server);
                data.delete(player.getUuid(), index);
                ServerPlayNetworking.send(player, OPEN_PORTAL_SCREEN, data.toPacket(player.getUuid()));
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(MEESEEKS_COMMAND, (server, player, handler, buf, responseSender) -> {
            int entityId = buf.readVarInt();
            int command = buf.readVarInt();
            server.execute(() -> {
                if (player.getWorld().getEntityById(entityId) instanceof MeeseeksEntity meeseeks
                        && meeseeks.isAlive() && meeseeks.isOwnedBy(player)
                        && player.squaredDistanceTo(meeseeks) <= 64.0D) {
                    MeeseeksEntity.Task[] tasks = {MeeseeksEntity.Task.WOOD, MeeseeksEntity.Task.HARVEST,
                            MeeseeksEntity.Task.GUARD, MeeseeksEntity.Task.ITEMS};
                    if (command >= 0 && command < tasks.length) meeseeks.setTask(tasks[command]);
                }
            });
        });
    }
}
