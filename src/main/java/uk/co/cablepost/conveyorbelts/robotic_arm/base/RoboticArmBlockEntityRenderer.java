package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3f;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.client.ConveyorBeltsClient;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodRoboticArmBlockEntity;

public class RoboticArmBlockEntityRenderer<T extends RoboticArmBlockEntity> implements BlockEntityRenderer<T> {

    public ResourceLocation ARM_MODEL_TEXTURE = null;
    public RoboticArmModel armModel;

    public RoboticArmBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.armModel = new RoboticArmModel(ctx.bakeLayer(ConveyorBeltsClient.ROBOTIC_ARM_MODEL_LAYER));
    }

    @Override
    public void render(RoboticArmBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {

        if(ARM_MODEL_TEXTURE == null){
            if(blockEntity instanceof WoodRoboticArmBlockEntity || blockEntity instanceof WoodFilterRoboticArmBlockEntity){
                ARM_MODEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/block/wood_robotic_arm_model.png");
            }
            if(blockEntity instanceof IronRoboticArmBlockEntity || blockEntity instanceof IronFilterRoboticArmBlockEntity){
                ARM_MODEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/block/iron_robotic_arm_model.png");
            }
            if(blockEntity instanceof GoldRoboticArmBlockEntity || blockEntity instanceof GoldFilterRoboticArmBlockEntity){
                ARM_MODEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/block/gold_robotic_arm_model.png");
            }
            if(blockEntity instanceof NetheriteRoboticArmBlockEntity || blockEntity instanceof NetheriteFilterRoboticArmBlockEntity){
                ARM_MODEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/block/netherite_robotic_arm_model.png");
            }
        }

        matrices.pushPose();

        matrices.translate(0.5, 1.5, 0.5);
        matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(180));

        Direction facing = blockEntity.getBlockState().getValue(RoboticArmBlock.FACING);

        float moveProgress = (float)blockEntity.movementProgress / (float)blockEntity.maxMovementProgress;

        if(blockEntity.actuallyHoldingItem){
            moveProgress = 1f - moveProgress;
        }

        float baseRotation = 0f;

        if (facing == Direction.NORTH) {
            baseRotation = 180f;
        } else if (facing == Direction.EAST) {
            baseRotation = 270f;
        } else if (facing == Direction.SOUTH) {
            baseRotation = 0f;
        } else if (facing == Direction.WEST) {
            baseRotation = 90f;
        }

        float shoulderYaw = baseRotation + (moveProgress * 180f);

        float reachMul = 40f;

        Direction reachingToDirection = facing;

        if(moveProgress > 0.5f) {
            reachingToDirection = facing.getOpposite();
        }

        if(blockEntity.getLevel() != null) {
            BlockState reachingToBlockState = blockEntity.getLevel().getBlockState(blockEntity.getBlockPos().relative(reachingToDirection));

            double maxYofOutline;

            if(reachingToBlockState.getBlock() instanceof RoboticArmBlock){
                maxYofOutline = 1f;
            }
            else {
                maxYofOutline = reachingToBlockState.getShape(
                        blockEntity.getLevel(),
                        blockEntity.getBlockPos(),
                        CollisionContext.empty()
                ).max(Direction.Axis.Y);
            }

            if(maxYofOutline > 0 && maxYofOutline < 2) {
                reachMul += (1f - maxYofOutline) * 120f;
            }
        }

        float arm1pitch = -45f + ((float)Math.pow(moveProgress - 0.5f, 2f) * 2f * reachMul);
        float elbowPitch = 120f - ((float)Math.pow(moveProgress - 0.5f, 2f) * 1f * reachMul);

        float degToRad = 0.0174533f;
        armModel.setArmAngles(
                shoulderYaw * degToRad,
                arm1pitch * degToRad,
                elbowPitch * degToRad
        );

        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderType.entitySolid(ARM_MODEL_TEXTURE));
        armModel.renderToBuffer(matrices, vertexConsumer, light, overlay, 0xFFFFFFFF);

        if(blockEntity.actuallyHoldingItem && !blockEntity.getItem(0).isEmpty()){
            ItemStack itemStack = blockEntity.getItem(0);

            BakedModel itemModel = Minecraft.getInstance().getItemRenderer().getModel(itemStack, blockEntity.getLevel(), null, 0);
            boolean hasDepth = itemModel.isGui3d();

            matrices.translate(0, 1.5f, 0);
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(0, 1, 0)).rotationDegrees(shoulderYaw));
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(arm1pitch));
            matrices.translate(0, -0.7, 0);
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(elbowPitch));
            matrices.translate(0, -0.8, 0);
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(90));

            if(hasDepth){
                matrices.translate(0, -0.07f, 0.05f);
                matrices.scale(1.1f, 1.1f, 1.1f);
            }
            else{
                matrices.translate(0, 0.02, 0.02f);
                matrices.scale(0.65f, 0.65f, 0.65f);
            }

            Minecraft.getInstance().getItemRenderer().renderStatic(itemStack, ItemDisplayContext.GROUND, light, overlay, matrices, vertexConsumers, blockEntity.getLevel(), 0);
        }

        matrices.popPose();
    }
}
