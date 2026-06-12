package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;

public class WoodFilterConveyorBeltBlockEntity extends FilterConveyorBeltBlockEntity{

    public WoodFilterConveyorBeltBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get());
        this.transferCooldown = ConveyorBelts.WOOD_TRANSFER_COOLDOWN;
        this.moveToCenterSpeed = ConveyorBelts.WOOD_MOVE_TO_CENTER_SPEED;
    }
}
