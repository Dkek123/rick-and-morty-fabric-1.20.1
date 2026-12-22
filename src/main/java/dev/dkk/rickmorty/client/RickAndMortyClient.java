package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.screen.MeeseeksScreen;
import dev.dkk.rickmorty.screen.GuidebookScreen;
import dev.dkk.rickmorty.screen.PortalScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.network.PacketByteBuf;

import java.util.ArrayList;
import java.util.List;

public class RickAndMortyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GlitchHud.register();
        EntityRendererRegistry.register(ModEntities.MEESEEKS, MeeseeksRenderer::new);
        EntityRendererRegistry.register(ModEntities.PORTAL_GATE, PortalGateRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(ButterRobotModel.LAYER, ButterRobotModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.BUTTER_ROBOT, ButterRobotRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(RiftMobModel.LAYER, RiftMobModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.RIFT_STALKER, RiftMobRenderer::new);
        EntityRendererRegistry.register(ModEntities.CRONENBERG_BRUTE, RiftMobRenderer::new);
        EntityRendererRegistry.register(ModEntities.VOID_LEECH, RiftMobRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.START_GLITCH, (client, handler, buf, responseSender) -> {
            int duration = buf.readVarInt();
            int style = buf.readVarInt();
            client.execute(() -> GlitchHud.start(duration, style));
        });

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_PORTAL_SCREEN, (client, handler, buf, responseSender) -> {
            PortalPacket packet = readPoints(buf);
            client.execute(() -> client.setScreen(new PortalScreen(packet.points(), packet.selected(),
                    packet.dimension(), packet.x(), packet.y(), packet.z())));
        });

        ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OPEN_GUIDEBOOK, (client, handler, buf, responseSender) ->
                client.execute(() -> client.setScreen(new GuidebookScreen())));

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
        String dimension = buf.readString(128);
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        return new PortalPacket(points, selected, dimension, x, y, z);
    }

    private record PortalPacket(List<PortalScreen.PointView> points, int selected,
                                String dimension, double x, double y, double z) { }
}
