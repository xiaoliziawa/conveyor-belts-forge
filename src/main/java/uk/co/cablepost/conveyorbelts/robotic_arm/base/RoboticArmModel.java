package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

public class RoboticArmModel extends Model {
    private static final String SHOULDER = "shoulder";
    private static final String ARM_1 = "arm_1";
    private static final String ELBOW = "elbow";
    private static final String ARM_2 = "arm_2";
    private static final String HAND = "hand";
    private final ModelPart root;

    private final ModelPart shoulder;
    private final ModelPart arm_1;
    private final ModelPart elbow;
    private final ModelPart arm_2;
    private final ModelPart hand;

    public RoboticArmModel(ModelPart root) {
        super(RenderType::entitySolid);
        this.root = root;

        this.shoulder = root.getChild(SHOULDER);
        this.arm_1 = shoulder.getChild(ARM_1);
        this.elbow = arm_1.getChild(ELBOW);
        this.arm_2 = elbow.getChild(ARM_2);
        this.hand = arm_2.getChild(HAND);
    }

    public static LayerDefinition getTexturedModelData() {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();

        PartDefinition shoulder = modelPartData.addOrReplaceChild(
                SHOULDER,
                CubeListBuilder
                        .create()
                        .texOffs(0, 0)
                        .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, 21.0F, 0.0F)
        );

        PartDefinition arm_1 = shoulder.addOrReplaceChild(
                ARM_1,
                CubeListBuilder
                        .create()
                        .texOffs(19, 0)
                        .addBox(-1.0F, -10.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(0.0F, 1.0F, 0.0F)
        );

        PartDefinition elbow = arm_1.addOrReplaceChild(
                ELBOW,
                CubeListBuilder
                        .create()
                        .texOffs(0, 0)
                        .addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(0.0F, -11.0F, 0.0F)
        );

        PartDefinition arm_2 = elbow.addOrReplaceChild(
                ARM_2,
                CubeListBuilder
                        .create()
                        .texOffs(19, 0)
                        .addBox(-1.0F, -9.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F)
        );

        arm_2.addOrReplaceChild(
                HAND,
                CubeListBuilder
                        .create()
                        .texOffs(0, 14)
                        .addBox(-3.0F, -2.0F, -2.0F, 6.0F, 2.0F, 4.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F)
        );

        arm_2.addOrReplaceChild(
                "finger_1",
                CubeListBuilder
                        .create()
                        .texOffs(0, 25)
                        .addBox(2.0F, -5.0F, -2.0F, 1.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F)
        );

        arm_2.addOrReplaceChild(
                "finger_2",
                CubeListBuilder
                        .create()
                        .texOffs(0, 25)
                        .addBox(-3.0F, -5.0F, -2.0F, 1.0F, 3.0F, 4.0F),
                PartPose.offset(0.0F, -8.0F, 0.0F)
        );

        return LayerDefinition.create(modelData, 64, 32);
    }

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.renderArm(matrices, vertices, light, overlay, color);
    }

    public void renderArm(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }

    public void setArmAngles(float shoulderYaw, float arm_1_pitch, float elbow_pitch) {
        shoulder.yRot = shoulderYaw;
        arm_1.xRot = arm_1_pitch;
        elbow.xRot = elbow_pitch;
    }
}
