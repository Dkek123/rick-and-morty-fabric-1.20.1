package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.RiftHostileEntity;
import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class RiftMobRenderer extends MobEntityRenderer<RiftHostileEntity, RiftMobModel> {
    public RiftMobRenderer(EntityRendererFactory.Context context) {
        super(context, new RiftMobModel(context.getPart(RiftMobModel.LAYER)), 0.55F);
    }

    @Override
    protected void scale(RiftHostileEntity entity, MatrixStack matrices, float tickDelta) {
        float scale = entity.getRenderScale();
        matrices.scale(scale, scale, scale);
    }

    @Override
    public Identifier getTexture(RiftHostileEntity entity) {
        return ModIds.id("textures/entity/" + entity.getTextureName() + ".png");
    }
}
