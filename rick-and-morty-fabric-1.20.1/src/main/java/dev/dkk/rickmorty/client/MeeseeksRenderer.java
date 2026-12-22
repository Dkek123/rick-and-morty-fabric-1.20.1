package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.MeeseeksEntity;
import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class MeeseeksRenderer extends MobEntityRenderer<MeeseeksEntity, BipedEntityModel<MeeseeksEntity>> {
    private static final Identifier TEXTURE = ModIds.id("textures/entity/meeseeks.png");

    public MeeseeksRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.48F);
    }

    @Override
    public Identifier getTexture(MeeseeksEntity entity) { return TEXTURE; }
}
