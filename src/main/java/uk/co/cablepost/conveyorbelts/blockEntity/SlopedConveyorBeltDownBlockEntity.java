package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltUp;

import java.util.Objects;

public class SlopedConveyorBeltDownBlockEntity extends SlopedConveyorBeltUpBlockEntity {

    public SlopedConveyorBeltDownBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(pos, state, blockEntityType);
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, SlopedConveyorBeltDownBlockEntity blockEntity) {

        boolean top = state.getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER;

        if(!blockEntity.copiedItemsFromBelowIfTop && top) {
            try {
                blockEntity.items = ((SlopedConveyorBeltDownBlockEntity) Objects.requireNonNull(world.getBlockEntity(pos.offset(0, -1, 0)))).items;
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
                    blockEntity.moveToNextBeltSloped(direction, i, false);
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
}
