package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;

public class IronSlopedConveyorBeltDownBlockEntity extends SlopedConveyorBeltDownBlockEntity {
    public IronSlopedConveyorBeltDownBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.IRON_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY.get());
        this.transferCooldown = ConveyorBelts.IRON_TRANSFER_COOLDOWN;
        this.moveToCenterSpeed = ConveyorBelts.IRON_MOVE_TO_CENTER_SPEED;
    }
}
