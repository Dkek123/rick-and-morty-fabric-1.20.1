package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.CronenbergBruteEntity;
import dev.dkk.rickmorty.entity.RiftHostileEntity;
import dev.dkk.rickmorty.entity.RiftStalkerEntity;
import dev.dkk.rickmorty.entity.VoidLeechEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Distinct silhouettes and animation profiles for each rift creature. */
public class RiftMobModel extends EntityModel<RiftHostileEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(new Identifier("rick_and_morty", "rift_mob"), "main");

    private final ModelPart root, head, body, leftArm, rightArm, leftLeg, rightLeg, tail, fins;
    private final ModelPart jaw, stalkerCrest, bruteShoulders, leechRing;

    public RiftMobModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        body = root.getChild("body");
        leftArm = root.getChild("left_arm");
        rightArm = root.getChild("right_arm");
        leftLeg = root.getChild("left_leg");
        rightLeg = root.getChild("right_leg");
        tail = root.getChild("tail");
        fins = root.getChild("fins");
        jaw = root.getChild("jaw");
        stalkerCrest = root.getChild("stalker_crest");
        bruteShoulders = root.getChild("brute_shoulders");
        leechRing = root.getChild("leech_ring");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        var root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .uv(32, 0).cuboid(-5.0F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F)
                        .uv(32, 0).cuboid(3.0F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 5.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create()
                        .uv(16, 16).cuboid(-4.0F, -6.0F, -2.0F, 8.0F, 12.0F, 4.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create()
                        .uv(40, 16).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .uv(48, 46).cuboid(-2.0F, 7.0F, -2.5F, 4.0F, 3.0F, 1.0F),
                ModelTransform.pivot(5.0F, 8.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create()
                        .uv(40, 16).cuboid(-2.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F)
                        .uv(48, 46).cuboid(-2.0F, 7.0F, -2.5F, 4.0F, 3.0F, 1.0F),
                ModelTransform.pivot(-5.0F, 8.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create()
                        .uv(0, 32).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                ModelTransform.pivot(2.0F, 18.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create()
                        .uv(0, 32).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F),
                ModelTransform.pivot(-2.0F, 18.0F, 0.0F));
        root.addChild("tail", ModelPartBuilder.create()
                        .uv(48, 32).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F)
                        .uv(56, 32).cuboid(-2.0F, 8.0F, -1.0F, 4.0F, 3.0F, 3.0F),
                ModelTransform.pivot(0.0F, 14.0F, 2.0F));
        root.addChild("fins", ModelPartBuilder.create()
                        .uv(40, 32).cuboid(-1.0F, -5.0F, 2.0F, 2.0F, 10.0F, 3.0F)
                        .uv(56, 0).cuboid(-4.0F, -5.0F, 2.0F, 3.0F, 4.0F, 2.0F)
                        .uv(56, 8).cuboid(1.0F, -5.0F, 2.0F, 3.0F, 4.0F, 2.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        root.addChild("jaw", ModelPartBuilder.create()
                        .uv(16, 0).cuboid(-3.0F, -1.0F, -4.5F, 6.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 9.0F, 0.0F));
        root.addChild("stalker_crest", ModelPartBuilder.create()
                        .uv(48, 0).cuboid(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 2.0F)
                        .uv(48, 8).cuboid(-3.0F, -5.0F, 0.0F, 2.0F, 5.0F, 2.0F)
                        .uv(48, 8).cuboid(1.0F, -5.0F, 0.0F, 2.0F, 5.0F, 2.0F),
                ModelTransform.pivot(0.0F, 5.0F, 3.0F));
        root.addChild("brute_shoulders", ModelPartBuilder.create()
                        .uv(0, 48).cuboid(-7.0F, -2.0F, -2.5F, 14.0F, 5.0F, 5.0F)
                        .uv(0, 58).cuboid(-6.0F, 1.0F, -3.0F, 12.0F, 3.0F, 6.0F),
                ModelTransform.pivot(0.0F, 8.0F, 0.0F));
        root.addChild("leech_ring", ModelPartBuilder.create()
                        .uv(32, 40).cuboid(-7.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F)
                        .uv(32, 44).cuboid(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 14.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(RiftHostileEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        boolean stalker = entity instanceof RiftStalkerEntity;
        boolean brute = entity instanceof CronenbergBruteEntity;
        boolean leech = entity instanceof VoidLeechEntity;

        jaw.visible = brute;
        stalkerCrest.visible = stalker;
        bruteShoulders.visible = brute;
        leechRing.visible = leech;
        leftLeg.visible = !leech;
        rightLeg.visible = !leech;
        fins.visible = !leech;

        head.xScale = brute ? 1.10F : (leech ? 1.18F : 0.82F);
        head.yScale = brute ? 1.08F : (leech ? 0.88F : 0.92F);
        body.xScale = brute ? 1.42F : (leech ? 1.02F : 0.76F);
        body.yScale = brute ? 1.22F : (leech ? 0.82F : 1.10F);
        body.zScale = brute ? 1.20F : 0.88F;
        leftArm.xScale = brute ? 1.48F : (leech ? 0.72F : 0.78F);
        rightArm.xScale = brute ? 1.48F : (leech ? 0.72F : 0.78F);
        leftArm.yScale = brute ? 1.18F : 1.0F;
        rightArm.yScale = brute ? 1.18F : 1.0F;
        tail.yScale = leech ? 0.70F : (brute ? 1.30F : 1.0F);

        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F + (leech ? 0.25F : 0.0F);

        float walk = limbDistance;
        rightArm.pitch = MathHelper.cos(limbAngle * 0.6662F) * (brute ? 0.75F : 1.8F) * walk;
        leftArm.pitch = MathHelper.cos(limbAngle * 0.6662F + MathHelper.PI) * (brute ? 0.75F : 1.8F) * walk;
        rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F + MathHelper.PI) * 1.35F * walk;
        leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.35F * walk;

        if (stalker) {
            tail.yaw = MathHelper.sin(animationProgress * 0.18F) * 0.58F;
            tail.pitch = 0.35F + MathHelper.sin(animationProgress * 0.12F) * 0.18F;
            stalkerCrest.roll = MathHelper.sin(animationProgress * 0.20F) * 0.14F;
            leftArm.roll = -0.25F;
            rightArm.roll = 0.25F;
        } else if (brute) {
            tail.yaw = MathHelper.sin(animationProgress * 0.06F) * 0.18F;
            tail.pitch = 0.50F;
            jaw.pitch = 0.10F + MathHelper.sin(animationProgress * 0.16F) * 0.12F;
            bruteShoulders.pitch = MathHelper.sin(animationProgress * 0.10F) * 0.07F;
            leftArm.pitch -= 0.18F;
            rightArm.pitch -= 0.18F;
        } else if (leech) {
            body.pitch = 0.38F + MathHelper.sin(animationProgress * 0.12F) * 0.08F;
            leftArm.pitch = -0.65F + MathHelper.sin(animationProgress * 0.20F) * 0.15F;
            rightArm.pitch = -0.65F - MathHelper.sin(animationProgress * 0.20F) * 0.15F;
            leftArm.roll = 0.70F;
            rightArm.roll = -0.70F;
            tail.pitch = 0.9F + MathHelper.sin(animationProgress * 0.14F) * 0.20F;
            leechRing.yaw = animationProgress * 0.09F;
            fins.pitch = 0.0F;
        } else {
            tail.yaw = MathHelper.sin(animationProgress * 0.10F) * 0.34F;
            tail.pitch = 0.20F + MathHelper.sin(animationProgress * 0.08F) * 0.12F;
        }
        fins.roll = MathHelper.sin(animationProgress * (leech ? 0.0F : 0.13F)) * 0.08F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       float red, float green, float blue, float alpha) {
        root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
