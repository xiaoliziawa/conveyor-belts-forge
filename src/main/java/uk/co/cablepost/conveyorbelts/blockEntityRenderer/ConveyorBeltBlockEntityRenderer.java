package uk.co.cablepost.conveyorbelts.blockEntityRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltUp;
import uk.co.cablepost.conveyorbelts.blockEntity.ConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltDownBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltUpBlockEntity;

import java.util.Objects;

public class ConveyorBeltBlockEntityRenderer<T extends ConveyorBeltBlockEntity> implements BlockEntityRenderer<T> {
    public ConveyorBeltBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super();
    }

    @Override
    public void render(ConveyorBeltBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {

        if(blockEntity instanceof SlopedConveyorBeltUpBlockEntity && blockEntity.getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER){
            return;
        }

        NonNullList<ItemStack> beltInv = blockEntity.items;

        matrices.pushPose();

        int forwardSlots = 3;
        int forwardSlotsSize = 3;

        if(blockEntity instanceof FilterConveyorBeltBlockEntity){
            forwardSlots = 4;
            forwardSlotsSize = 3;
        }

        for(int i = 0; i < forwardSlots; i++) {
            if (!beltInv.get(i).isEmpty()) {
                float cooldownOffset = getTransferCooldownOffset(blockEntity, i);
                float offset =
                        (
                                i +
                                        cooldownOffset
                        ) /
                                (float) forwardSlotsSize;

                float sidewaysOffset = (float)blockEntity.transferSidewaysOffset[i] / 100f;

                if(blockEntity instanceof FilterConveyorBeltBlockEntity filterConveyorBeltBlockEntity){
                    if (i == 2 && filterConveyorBeltBlockEntity.outputMode != FilterConveyorBeltBlockEntity.OUTPUT_MODE_LEFT_FRONT) {
                        renderBeltItem(blockEntity, matrices, vertexConsumers, light, overlay, beltInv.get(2), 0.5f, -getTransferCooldownOffset(blockEntity, 2) / 2);
                        continue;
                    }
                    if (i == 3 && filterConveyorBeltBlockEntity.outputMode != FilterConveyorBeltBlockEntity.OUTPUT_MODE_RIGHT_FRONT) {
                        renderBeltItem(blockEntity, matrices, vertexConsumers, light, overlay, beltInv.get(3), 0.5f, getTransferCooldownOffset(blockEntity, 3) / 2);
                        continue;
                    }
                }

                matrices.pushPose();
                renderBeltItem(blockEntity, matrices, vertexConsumers, light, overlay, beltInv.get(i), Math.min(offset, 1f), sidewaysOffset);
                matrices.popPose();
            }
        }

        matrices.popPose();
    }

    public float getTransferCooldownOffset(ConveyorBeltBlockEntity blockEntity, int slot){
        return 1f - ((float) blockEntity.transferCooldownCounter[slot] / (float) blockEntity.transferCooldown);
    }

    public void renderBeltItem(ConveyorBeltBlockEntity blockEntity, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay, ItemStack itemStack, float offset, float sidewaysOffset){
        Direction facing = blockEntity.getBlockState().getValue(ConveyorBelt.FACING);

        Vec3 translated = new Vec3(0, 0, 0);

        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(itemStack, blockEntity.getLevel(), null, 0);
        boolean hasDepth = model.isGui3d();

        float height = hasDepth ? 0.31f : 0.39f;
        float itemScale = 0.7f;

        Direction slopeDir = null;

        if(blockEntity instanceof SlopedConveyorBeltDownBlockEntity){
            height += 1f - offset;

            slopeDir = facing;
        }
        else if(blockEntity instanceof SlopedConveyorBeltUpBlockEntity){
            height += offset;

            slopeDir = facing.getOpposite();
        }

        if (facing == Direction.NORTH) {
            translated = new Vec3(0.5f + sidewaysOffset, height, 1 - offset);
        } else if (facing == Direction.EAST) {
            translated = new Vec3(offset, height, 0.5f + sidewaysOffset);
        } else if (facing == Direction.SOUTH) {
            translated = new Vec3(0.5f - sidewaysOffset, height, offset);
        } else if (facing == Direction.WEST) {
            translated = new Vec3(1 - offset, height, 0.5f - sidewaysOffset);
        }

        matrices.translate(translated.x(), translated.y(), translated.z());

        if(slopeDir == Direction.NORTH){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(-45));
        }
        else if(slopeDir == Direction.SOUTH){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(45));
        }
        else if(slopeDir == Direction.EAST){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(0, 0, 1)).rotationDegrees(-45));
        }
        else if(slopeDir == Direction.WEST){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(0, 0, 1)).rotationDegrees(45));
        }

        if(!hasDepth){
            matrices.translate(0f, 0f, -0.08f);
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(90));
            matrices.scale(itemScale, itemScale, itemScale);
        }

        Minecraft.getInstance().getItemRenderer().renderStatic(itemStack, ItemDisplayContext.GROUND, light, overlay, matrices, vertexConsumers, blockEntity.getLevel(), 0);

        if(!hasDepth){
            matrices.scale(1/itemScale, 1/itemScale, 1/itemScale);
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(-90));
            matrices.translate(0f, 0f, 0.08f);
        }

        if(slopeDir == Direction.NORTH){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(45));
        }
        else if(slopeDir == Direction.SOUTH){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(1, 0, 0)).rotationDegrees(-45));
        }
        else         if(slopeDir == Direction.EAST){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(0, 0, 1)).rotationDegrees(45));
        }
        else if(slopeDir == Direction.WEST){
            matrices.mulPose(com.mojang.math.Axis.of(new Vector3f(0, 0, 1)).rotationDegrees(-45));
        }

        matrices.translate(-translated.x(), -translated.y(), -translated.z());
    }
}
