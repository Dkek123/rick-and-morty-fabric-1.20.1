package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.screen.PortalScreen;
import dev.dkk.rickmorty.screen.MeeseeksScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;

import java.util.ArrayList;
import java.util.List;

public class RickAndMortyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.MEESEEKS, MeeseeksRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_PORTAL_SCREEN, (client, handler, buf, responseSender) -> {
            PortalPacket packet = readPoints(buf);
            client.execute(() -> client.setScreen(new PortalScreen(packet.points(), packet.selected())));
        });

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_MEESEEKS_SCREEN, (client, handler, buf, responseSender) -> {
            int entityId = buf.readVarInt();
            client.execute(() -> client.setScreen(new MeeseeksScreen(entityId)));
        });
    }

    private static PortalPacket readPoints(PacketByteBuf buf) {
        int count = Math.min(buf.readVarInt(), 32);
        int selected = buf.readVarInt();
        List<PortalScreen.PointView> points = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            points.add(new PortalScreen.PointView(buf.readString(64), buf.readString(128),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat()));
        }
        return new PortalPacket(points, selected);
    }

    private record PortalPacket(List<PortalScreen.PointView> points, int selected) { }
}
