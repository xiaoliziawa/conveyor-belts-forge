package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;

public class IronConveyorBeltBlockEntity extends ConveyorBeltBlockEntity {
    public IronConveyorBeltBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.IRON_CONVEYOR_BELT_BLOCK_ENTITY.get());
        this.transferCooldown = ConveyorBelts.IRON_TRANSFER_COOLDOWN;
        this.moveToCenterSpeed = ConveyorBelts.IRON_MOVE_TO_CENTER_SPEED;
    }
}
