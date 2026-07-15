package uk.co.cablepost.conveyorbelts.robotic_arm.netherite;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlock;
import net.minecraft.world.level.block.EntityBlock;

public class NetheriteRoboticArmBlock extends RoboticArmBlock {

    public NetheriteRoboticArmBlock(Properties settings) {
        super(settings, false);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NetheriteRoboticArmBlockEntity(pos, state);
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (type != ConveyorBelts.NETHERITE_ROBOTIC_ARM_BLOCK_ENTITY.get()) return null;
        BlockEntityTicker<NetheriteRoboticArmBlockEntity> ticker;
        if (level.isClientSide()) {
            ticker = NetheriteRoboticArmBlockEntity::clientTick;
        } else {
            ticker = NetheriteRoboticArmBlockEntity::serverTick;
        }
        return (BlockEntityTicker<T>) ticker;
    }
}
