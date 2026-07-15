package uk.co.cablepost.conveyorbelts.robotic_arm.iron;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlockEntity;

public class IronRoboticArmBlockEntity extends RoboticArmBlockEntity {
    public IronRoboticArmBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.IRON_ROBOTIC_ARM_BLOCK_ENTITY.get());
        this.maxMovementProgress = ConveyorBelts.IRON_ROBOTIC_ARM_SPEED;
    }
}
