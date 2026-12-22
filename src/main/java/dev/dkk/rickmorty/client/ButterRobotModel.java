package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.ButterRobotEntity;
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

/** A compact, boxy service robot with a visible butter tray instead of a scaled player rig. */
public class ButterRobotModel extends EntityModel<ButterRobotEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(new Identifier("rick_and_morty", "butter_robot"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart tray;
    private final ModelPart antenna;

    public ButterRobotModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.tray = root.getChild("tray");
        this.antenna = root.getChild("antenna");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        var root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create()
                        .uv(0, 0).cuboid(-4.0F, -3.5F, -4.0F, 8.0F, 7.0F, 8.0F)
                        .uv(40, 0).cuboid(-1.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 6.0F, 0.0F));
        root.addChild("body", ModelPartBuilder.create()
                        .uv(0, 16).cuboid(-4.0F, -4.0F, -2.5F, 8.0F, 8.0F, 5.0F),
                ModelTransform.pivot(0.0F, 13.0F, 0.0F));
        root.addChild("left_arm", ModelPartBuilder.create()
                        .uv(32, 16).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                ModelTransform.pivot(5.0F, 10.0F, 0.0F));
        root.addChild("right_arm", ModelPartBuilder.create()
                        .uv(44, 16).cuboid(-1.5F, -1.0F, -1.5F, 3.0F, 7.0F, 3.0F),
                ModelTransform.pivot(-5.0F, 10.0F, 0.0F));
        root.addChild("left_leg", ModelPartBuilder.create()
                        .uv(0, 32).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                ModelTransform.pivot(2.0F, 17.0F, 0.0F));
        root.addChild("right_leg", ModelPartBuilder.create()
                        .uv(12, 32).cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F),
                ModelTransform.pivot(-2.0F, 17.0F, 0.0F));
        root.addChild("tray", ModelPartBuilder.create()
                        .uv(24, 32).cuboid(-3.5F, -0.5F, -5.0F, 7.0F, 1.0F, 4.0F)
                        .uv(24, 39).cuboid(-2.0F, -1.5F, -4.0F, 4.0F, 1.0F, 2.0F),
                ModelTransform.pivot(0.0F, 14.0F, 0.0F));
        root.addChild("antenna", ModelPartBuilder.create()
                        .uv(40, 32).cuboid(-0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F)
                        .uv(44, 32).cuboid(-1.0F, -4.0F, -1.0F, 2.0F, 2.0F, 2.0F),
                ModelTransform.pivot(0.0F, 3.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(ButterRobotEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F + MathHelper.sin(animationProgress * 0.08F) * 0.025F;
        leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.2F * limbDistance;
        rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F + MathHelper.PI) * 1.2F * limbDistance;
        leftArm.pitch = -0.12F + MathHelper.cos(limbAngle * 0.6662F + MathHelper.PI) * 0.35F * limbDistance;
        rightArm.pitch = 0.18F + MathHelper.cos(limbAngle * 0.6662F) * 0.35F * limbDistance;
        tray.roll = MathHelper.sin(animationProgress * 0.15F) * 0.035F;
        antenna.roll = MathHelper.sin(animationProgress * 0.20F) * 0.10F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       float red, float green, float blue, float alpha) {
        root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
