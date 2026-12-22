package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.PortalGateEntity;
import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** One double-sided quad; animation samples a single frame from the vertical strip. */
public class PortalGateRenderer extends EntityRenderer<PortalGateEntity> {
    private static final Identifier TEXTURE = ModIds.id("textures/entity/portal_gate.png");
    private static final int FRAMES = 8;
    private static final int FRAME_TICKS = 3;
    public PortalGateRenderer(EntityRendererFactory.Context context) { super(context); this.shadowRadius = 0.0F; }

    @Override
    public void render(PortalGateEntity entity, float yaw, float tickDelta, MatrixStack matrices,
                       VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entity.getYaw()));
        matrices.translate(0.0D, 1.18D, 0.0D);
        int frame = Math.floorMod(entity.age + (int)(tickDelta * 20.0F), FRAMES * FRAME_TICKS) / FRAME_TICKS;
        float vTop = frame / (float) FRAMES;
        float vBottom = (frame + 1) / (float) FRAMES;
        VertexConsumer vertices = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(TEXTURE));
        MatrixStack.Entry entry = matrices.peek();
        float w = 0.82F, h = 1.17F;
        draw(vertices, entry, -w, -h, 0, 0, vBottom, light);
        draw(vertices, entry,  w, -h, 0, 1, vBottom, light);
        draw(vertices, entry,  w,  h, 0, 1, vTop, light);
        draw(vertices, entry, -w,  h, 0, 0, vTop, light);
        matrices.pop();
    }

    private static void draw(VertexConsumer c, MatrixStack.Entry e, float x,float y,float z,float u,float v,int light) {
        c.vertex(e.getPositionMatrix(),x,y,z).color(255,255,255,255).texture(u,v)
                .overlay(OverlayTexture.DEFAULT_UV).light(light)
                .normal(e.getNormalMatrix(),0,0,1).next();
    }
    @Override public Identifier getTexture(PortalGateEntity entity) { return TEXTURE; }
}
