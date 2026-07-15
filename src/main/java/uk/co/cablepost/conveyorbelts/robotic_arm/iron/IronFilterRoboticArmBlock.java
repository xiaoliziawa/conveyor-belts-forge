package uk.co.cablepost.conveyorbelts.robotic_arm.iron;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.filter.FilterRoboticArmBlock;
import net.minecraft.world.level.block.EntityBlock;

public class IronFilterRoboticArmBlock extends FilterRoboticArmBlock {

    public IronFilterRoboticArmBlock(Properties settings) {
        super(settings, false);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IronFilterRoboticArmBlockEntity(pos, state);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ConveyorBelts.IRON_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get()) return null;
        BlockEntityTicker<IronFilterRoboticArmBlockEntity> ticker;
        if (level.isClientSide()) {
            ticker = IronFilterRoboticArmBlockEntity::clientTick;
        } else {
            ticker = IronFilterRoboticArmBlockEntity::serverTick;
        }
        return (BlockEntityTicker<T>) ticker;
    }
}
