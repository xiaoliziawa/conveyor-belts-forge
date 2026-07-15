package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.client.ConveyorBeltsClient;
import uk.co.cablepost.conveyorbelts.client.render.RoboticArmRenderState;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodRoboticArmBlockEntity;

public class RoboticArmBlockEntityRenderer<T extends RoboticArmBlockEntity>
        implements BlockEntityRenderer<T, RoboticArmRenderState> {
    private static final Identifier WOOD_TEXTURE = ConveyorBelts.id("textures/block/wood_robotic_arm_model.png");
    private static final Identifier IRON_TEXTURE = ConveyorBelts.id("textures/block/iron_robotic_arm_model.png");
    private static final Identifier GOLD_TEXTURE = ConveyorBelts.id("textures/block/gold_robotic_arm_model.png");
    private static final Identifier NETHERITE_TEXTURE = ConveyorBelts.id("textures/block/netherite_robotic_arm_model.png");
    private static final float DEFAULT_REACH_MULTIPLIER = 40.0F;
    private static final float HEIGHT_REACH_MULTIPLIER = 120.0F;
    private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);

    private final RoboticArmModel armModel;
    private final ItemModelResolver itemModelResolver;

    public RoboticArmBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.armModel = new RoboticArmModel(context.bakeLayer(ConveyorBeltsClient.ROBOTIC_ARM_MODEL_LAYER));
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public RoboticArmRenderState createRenderState() {
        return new RoboticArmRenderState();
    }

    @Override
    public void extractRenderState(
            T blockEntity,
            RoboticArmRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.facing = blockEntity.getBlockState().getValue(RoboticArmBlock.FACING);
        state.movementProgress = (float) blockEntity.movementProgress / Math.max(blockEntity.maxMovementProgress, 1);
        state.holdingItem = blockEntity.actuallyHoldingItem && !blockEntity.getItem(0).isEmpty();
        if (blockEntity.actuallyHoldingItem) {
            state.movementProgress = 1.0F - state.movementProgress;
        }

        state.texture = getTexture(blockEntity);
        state.reachMultiplier = getReachMultiplier(blockEntity, state.facing, state.movementProgress);
        ItemStack heldStack = state.holdingItem ? blockEntity.getItem(0) : ItemStack.EMPTY;
        this.itemModelResolver.updateForTopItem(state.heldItem, heldStack, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, 0);
    }

    @Override
    public void submit(
            RoboticArmRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera
    ) {
        float baseRotation = switch (state.facing) {
            case NORTH -> 180.0F;
            case EAST -> 270.0F;
            case SOUTH -> 0.0F;
            case WEST -> 90.0F;
            default -> 0.0F;
        };
        float centeredProgress = state.movementProgress - 0.5F;
        float progressCurve = centeredProgress * centeredProgress;
        float shoulderYawDegrees = baseRotation + state.movementProgress * 180.0F;
        float firstArmPitchDegrees = -45.0F + progressCurve * 2.0F * state.reachMultiplier;
        float elbowPitchDegrees = 120.0F - progressCurve * state.reachMultiplier;

        state.shoulderYaw = shoulderYawDegrees * DEGREES_TO_RADIANS;
        state.firstArmPitch = firstArmPitchDegrees * DEGREES_TO_RADIANS;
        state.elbowPitch = elbowPitchDegrees * DEGREES_TO_RADIANS;

        poseStack.pushPose();
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        submitNodeCollector.submitModel(
                armModel,
                state,
                poseStack,
                state.texture,
                state.lightCoords,
                OverlayTexture.NO_OVERLAY,
                0,
                state.breakProgress
        );

        if (state.holdingItem && !state.heldItem.isEmpty()) {
            poseStack.translate(0.0F, 1.5F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(shoulderYawDegrees));
            poseStack.mulPose(Axis.XP.rotationDegrees(firstArmPitchDegrees));
            poseStack.translate(0.0F, -0.7F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(elbowPitchDegrees));
            poseStack.translate(0.0F, -0.8F, 0.0F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));

            if (state.heldItem.usesBlockLight()) {
                poseStack.translate(0.0F, -0.07F, 0.05F);
                poseStack.scale(1.1F, 1.1F, 1.1F);
            } else {
                poseStack.translate(0.0F, 0.02F, 0.02F);
                poseStack.scale(0.65F, 0.65F, 0.65F);
            }

            state.heldItem.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }

        poseStack.popPose();
    }

    private static Identifier getTexture(RoboticArmBlockEntity blockEntity) {
        if (blockEntity instanceof WoodRoboticArmBlockEntity || blockEntity instanceof WoodFilterRoboticArmBlockEntity) {
            return WOOD_TEXTURE;
        }
        if (blockEntity instanceof IronRoboticArmBlockEntity || blockEntity instanceof IronFilterRoboticArmBlockEntity) {
            return IRON_TEXTURE;
        }
        if (blockEntity instanceof GoldRoboticArmBlockEntity || blockEntity instanceof GoldFilterRoboticArmBlockEntity) {
            return GOLD_TEXTURE;
        }
        if (blockEntity instanceof NetheriteRoboticArmBlockEntity || blockEntity instanceof NetheriteFilterRoboticArmBlockEntity) {
            return NETHERITE_TEXTURE;
        }
        return WOOD_TEXTURE;
    }

    private static float getReachMultiplier(RoboticArmBlockEntity blockEntity, Direction facing, float movementProgress) {
        if (blockEntity.getLevel() == null) {
            return DEFAULT_REACH_MULTIPLIER;
        }

        Direction reachingDirection = movementProgress > 0.5F ? facing.getOpposite() : facing;
        BlockState targetState = blockEntity.getLevel().getBlockState(blockEntity.getBlockPos().relative(reachingDirection));
        double maxOutlineHeight = targetState.getBlock() instanceof RoboticArmBlock
                ? 1.0
                : targetState.getShape(blockEntity.getLevel(), blockEntity.getBlockPos(), CollisionContext.empty()).max(Direction.Axis.Y);

        if (maxOutlineHeight > 0.0 && maxOutlineHeight < 2.0) {
            return DEFAULT_REACH_MULTIPLIER + (float) (1.0 - maxOutlineHeight) * HEIGHT_REACH_MULTIPLIER;
        }
        return DEFAULT_REACH_MULTIPLIER;
    }
}
