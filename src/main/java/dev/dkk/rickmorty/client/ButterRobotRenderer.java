package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.ButterRobotEntity;
import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class ButterRobotRenderer extends MobEntityRenderer<ButterRobotEntity, BipedEntityModel<ButterRobotEntity>> {
    private static final Identifier TEXTURE = ModIds.id("textures/entity/butter_robot.png");

    public ButterRobotRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.18F);
    }

    @Override
    public void render(ButterRobotEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.scale(0.50F, 0.50F, 0.50F);
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        matrices.pop();
    }

    @Override
    public Identifier getTexture(ButterRobotEntity entity) { return TEXTURE; }
}
