package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import uk.co.cablepost.conveyorbelts.client.render.RoboticArmRenderState;

public class RoboticArmModel extends Model<RoboticArmRenderState> {
    private static final String SHOULDER = "shoulder";
    private static final String ARM_1 = "arm_1";
    private static final String ELBOW = "elbow";
    private static final String ARM_2 = "arm_2";
    private static final String HAND = "hand";
    private final ModelPart shoulder;
    private final ModelPart arm_1;
    private final ModelPart elbow;

    public RoboticArmModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);

        this.shoulder = root.getChild(SHOULDER);
        this.arm_1 = shoulder.getChild(ARM_1);
        this.elbow = arm_1.getChild(ELBOW);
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
    public void setupAnim(RoboticArmRenderState state) {
        super.setupAnim(state);
        shoulder.yRot = state.shoulderYaw;
        arm_1.xRot = state.firstArmPitch;
        elbow.xRot = state.elbowPitch;
    }
}
