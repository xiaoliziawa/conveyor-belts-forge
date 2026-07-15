package uk.co.cablepost.conveyorbelts.robotic_arm.gold;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlockEntity;

public class GoldRoboticArmBlockEntity extends RoboticArmBlockEntity {
    public GoldRoboticArmBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state, ConveyorBelts.GOLD_ROBOTIC_ARM_BLOCK_ENTITY.get());
        this.maxMovementProgress = ConveyorBelts.GOLD_ROBOTIC_ARM_SPEED;
    }
}
