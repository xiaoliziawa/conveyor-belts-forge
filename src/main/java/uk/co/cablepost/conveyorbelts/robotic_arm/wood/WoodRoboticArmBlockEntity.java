package uk.co.cablepost.conveyorbelts.robotic_arm.wood;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlockEntity;

public class WoodRoboticArmBlockEntity extends RoboticArmBlockEntity {
    public WoodRoboticArmBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.WOOD_ROBOTIC_ARM_BLOCK_ENTITY.get());
        this.maxMovementProgress = ConveyorBelts.WOOD_ROBOTIC_ARM_SPEED;
    }
}
