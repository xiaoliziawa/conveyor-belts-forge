package uk.co.cablepost.conveyorbelts.blockEntityRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltUp;
import uk.co.cablepost.conveyorbelts.blockEntity.ConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltDownBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltUpBlockEntity;
import uk.co.cablepost.conveyorbelts.client.render.ConveyorBeltRenderState;

public class ConveyorBeltBlockEntityRenderer<T extends ConveyorBeltBlockEntity>
        implements BlockEntityRenderer<T, ConveyorBeltRenderState> {
    private static final float FLAT_ITEM_HEIGHT = 0.39F;
    private static final float BLOCK_ITEM_HEIGHT = 0.31F;
    private static final float FLAT_ITEM_SCALE = 0.7F;

    private final ItemModelResolver itemModelResolver;

    public ConveyorBeltBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public ConveyorBeltRenderState createRenderState() {
        return new ConveyorBeltRenderState();
    }

    @Override
    public void extractRenderState(
            T blockEntity,
            ConveyorBeltRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.facing = blockEntity.getBlockState().getValue(ConveyorBelt.FACING);
        state.transferCooldown = Math.max(blockEntity.transferCooldown, 1);
        state.slopedUp = blockEntity instanceof SlopedConveyorBeltUpBlockEntity;
        state.slopedDown = blockEntity instanceof SlopedConveyorBeltDownBlockEntity;
        state.upperHalf = state.slopedUp
                && blockEntity.getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER;
        state.renderedSlots = blockEntity instanceof FilterConveyorBeltBlockEntity ? 4 : 3;
        state.outputMode = blockEntity instanceof FilterConveyorBeltBlockEntity filter ? filter.outputMode : 0;

        for (int slot = 0; slot < ConveyorBeltRenderState.MAX_RENDERED_SLOTS; slot++) {
            ItemStack stack = slot < blockEntity.items.size() ? blockEntity.items.get(slot) : ItemStack.EMPTY;
            this.itemModelResolver.updateForTopItem(state.items[slot], stack, ItemDisplayContext.GROUND, blockEntity.getLevel(), null, slot);
            state.transferCooldownCounters[slot] = slot < blockEntity.transferCooldownCounter.length
                    ? blockEntity.transferCooldownCounter[slot]
                    : 0;
            state.sidewaysOffsets[slot] = slot < blockEntity.transferSidewaysOffset.length
                    ? blockEntity.transferSidewaysOffset[slot]
                    : 0;
        }
    }

    @Override
    public void submit(
            ConveyorBeltRenderState state,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState camera
    ) {
        if (state.upperHalf) {
            return;
        }

        for (int slot = 0; slot < state.renderedSlots; slot++) {
            ItemStackRenderState item = state.items[slot];
            if (item.isEmpty()) {
                continue;
            }

            float cooldownOffset = getTransferCooldownOffset(state, slot);
            if (state.renderedSlots == 4) {
                if (slot == 2 && state.outputMode != FilterConveyorBeltBlockEntity.OUTPUT_MODE_LEFT_FRONT) {
                    renderBeltItem(state, item, poseStack, submitNodeCollector, 0.5F, -cooldownOffset / 2.0F);
                    continue;
                }
                if (slot == 3 && state.outputMode != FilterConveyorBeltBlockEntity.OUTPUT_MODE_RIGHT_FRONT) {
                    renderBeltItem(state, item, poseStack, submitNodeCollector, 0.5F, cooldownOffset / 2.0F);
                    continue;
                }
            }

            float offset = Math.min((slot + cooldownOffset) / 3.0F, 1.0F);
            float sidewaysOffset = state.sidewaysOffsets[slot] / 100.0F;
            renderBeltItem(state, item, poseStack, submitNodeCollector, offset, sidewaysOffset);
        }
    }

    private static float getTransferCooldownOffset(ConveyorBeltRenderState state, int slot) {
        return 1.0F - (float) state.transferCooldownCounters[slot] / state.transferCooldown;
    }

    private static void renderBeltItem(
            ConveyorBeltRenderState state,
            ItemStackRenderState item,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            float offset,
            float sidewaysOffset
    ) {
        boolean hasDepth = item.usesBlockLight();
        float height = hasDepth ? BLOCK_ITEM_HEIGHT : FLAT_ITEM_HEIGHT;
        Direction slopeDirection = null;

        if (state.slopedDown) {
            height += 1.0F - offset;
            slopeDirection = state.facing;
        } else if (state.slopedUp) {
            height += offset;
            slopeDirection = state.facing.getOpposite();
        }

        poseStack.pushPose();
        translateForFacing(poseStack, state.facing, height, offset, sidewaysOffset);
        rotateForSlope(poseStack, slopeDirection);

        if (!hasDepth) {
            poseStack.translate(0.0F, 0.0F, -0.08F);
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            poseStack.scale(FLAT_ITEM_SCALE, FLAT_ITEM_SCALE, FLAT_ITEM_SCALE);
        }

        item.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    private static void translateForFacing(PoseStack poseStack, Direction facing, float height, float offset, float sidewaysOffset) {
        switch (facing) {
            case NORTH -> poseStack.translate(0.5F + sidewaysOffset, height, 1.0F - offset);
            case EAST -> poseStack.translate(offset, height, 0.5F + sidewaysOffset);
            case SOUTH -> poseStack.translate(0.5F - sidewaysOffset, height, offset);
            case WEST -> poseStack.translate(1.0F - offset, height, 0.5F - sidewaysOffset);
            default -> {
            }
        }
    }

    private static void rotateForSlope(PoseStack poseStack, @Nullable Direction slopeDirection) {
        if (slopeDirection == null) {
            return;
        }

        switch (slopeDirection) {
            case NORTH -> poseStack.mulPose(Axis.XP.rotationDegrees(-45.0F));
            case SOUTH -> poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
            case EAST -> poseStack.mulPose(Axis.ZP.rotationDegrees(-45.0F));
            case WEST -> poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
            default -> {
            }
        }
    }
}
