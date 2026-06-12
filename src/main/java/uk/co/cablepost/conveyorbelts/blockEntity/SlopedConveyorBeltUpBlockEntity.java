package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltUp;

import java.util.Objects;

public class SlopedConveyorBeltUpBlockEntity extends ConveyorBeltBlockEntity {

    public Boolean copiedItemsFromBelowIfTop = false;

    public SlopedConveyorBeltUpBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(pos, state, blockEntityType);
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, SlopedConveyorBeltUpBlockEntity blockEntity) {

        boolean top = state.getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER;

        if(!blockEntity.copiedItemsFromBelowIfTop && top) {
            try {
                SlopedConveyorBeltUpBlockEntity be = ((SlopedConveyorBeltUpBlockEntity) Objects.requireNonNull(world.getBlockEntity(pos.offset(0, -1, 0))));
                blockEntity.items = be.items;
                blockEntity.transferCooldownCounter = be.transferCooldownCounter;
                blockEntity.transferSidewaysOffset = be.transferSidewaysOffset;
            }
            catch(java.lang.NullPointerException e){
                blockEntity.copiedItemsFromBelowIfTop = true;
                return;
            }
            blockEntity.copiedItemsFromBelowIfTop = true;
        }

        if(!state.getValue(ConveyorBelt.ENABLED) || top){
            blockEntity.updateSlotActuallyEmptyHack();
            return;
        }

        for(int i = 0; i < 3; i++) {
            if(blockEntity.getItem(i).isEmpty()){
                blockEntity.resetCooldowns(i);
                continue;
            }

            blockEntity.updateCooldowns(i);

            if (blockEntity.transferCooldownCounter[i] <= 0) {
                blockEntity.transferCooldownCounter[i] = 0;

                if(i == 2){
                    Direction direction = state.getValue(ConveyorBelt.FACING);
                    blockEntity.moveToNextBeltSloped(direction, i, true);
                }
                else {
                    if(transferToEmpty(blockEntity, i, blockEntity, i + 1)){
                        blockEntity.transferCooldownCounter[i + 1] = blockEntity.transferCooldown;
                        blockEntity.transferSidewaysOffset[i + 1] = blockEntity.transferSidewaysOffset[i];
                        blockEntity.setChanged();
                    }
                }
            }
        }

        blockEntity.updateSlotActuallyEmptyHack();
    }

    public boolean moveToNextBeltSloped(Direction direction, int fromSlot, boolean up){
        ConveyorBeltBlockEntity conveyorBlockEntityInfront = getConveyorBlockEntityAt(level, worldPosition.relative(direction).offset(0, (up ? 1 : 0), 0));

        return moveToNextBelt(direction, fromSlot, conveyorBlockEntityInfront);
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        if(!copiedItemsFromBelowIfTop && getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER){
            return false;
        }

        return super.canPlaceItemThroughFace(slot, stack, dir);
    }

    @Override
    public boolean canMoveHereFromSide(Level world, int sideIndex){
        if(getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER){
            return false;
        }
        return super.canMoveHereFromSide(level, sideIndex);
    }

    @Override
    public void setChanged() {

        if(getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER){
            try {
                SlopedConveyorBeltUpBlockEntity be = ((SlopedConveyorBeltUpBlockEntity) Objects.requireNonNull(level.getBlockEntity(worldPosition.offset(0, -1, 0))));
                be.setChanged();
            }
            catch(java.lang.NullPointerException ignored){
            }
        }

        super.setChanged();
    }
}
