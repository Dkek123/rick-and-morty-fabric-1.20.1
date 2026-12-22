package dev.dkk.rickmorty.client;

import dev.dkk.rickmorty.entity.RiftHostileEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.util.math.MatrixStack;

/** Custom rift creature silhouette: horned head, long forearms, dorsal fins and a segmented tail. */
public class RiftMobModel extends EntityModel<RiftHostileEntity> {
    public static final EntityModelLayer LAYER =
            new EntityModelLayer(new Identifier("rick_and_morty", "rift_mob"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart tail;
    private final ModelPart fins;

    public RiftMobModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.tail = root.getChild("tail");
        this.fins = root.getChild("fins");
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
                        .uv(16, 16).cuboid(-4.0F, -6.0F, -2.0F, 8.0F, 12.0F, 4.0F)
                        .uv(40, 32).cuboid(-2.0F, -4.0F, -3.0F, 4.0F, 8.0F, 1.0F),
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
                        .uv(48, 32).cuboid(-1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F),
                ModelTransform.pivot(0.0F, 14.0F, 2.0F));
        root.addChild("fins", ModelPartBuilder.create()
                        .uv(40, 32).cuboid(-1.0F, -5.0F, 2.0F, 2.0F, 10.0F, 3.0F),
                ModelTransform.pivot(0.0F, 12.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(RiftHostileEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;
        rightArm.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.8F * limbDistance;
        leftArm.pitch = MathHelper.cos(limbAngle * 0.6662F + 3.1415927F) * 1.8F * limbDistance;
        rightLeg.pitch = MathHelper.cos(limbAngle * 0.6662F + 3.1415927F) * 1.35F * limbDistance;
        leftLeg.pitch = MathHelper.cos(limbAngle * 0.6662F) * 1.35F * limbDistance;
        tail.yaw = MathHelper.sin(animationProgress * 0.10F) * 0.34F;
        tail.pitch = 0.20F + MathHelper.sin(animationProgress * 0.08F) * 0.12F;
        fins.roll = MathHelper.sin(animationProgress * 0.13F) * 0.08F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       float red, float green, float blue, float alpha) {
        root.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
