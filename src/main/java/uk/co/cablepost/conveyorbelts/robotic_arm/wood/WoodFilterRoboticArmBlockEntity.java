package uk.co.cablepost.conveyorbelts.robotic_arm.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.filter.FilterRoboticArmBlockEntity;

public class WoodFilterRoboticArmBlockEntity extends FilterRoboticArmBlockEntity {
    public WoodFilterRoboticArmBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.WOOD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get());
        this.maxMovementProgress = ConveyorBelts.WOOD_ROBOTIC_ARM_SPEED;
    }
}
