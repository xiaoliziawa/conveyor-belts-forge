package uk.co.cablepost.conveyorbelts.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.GoldFilterConveyorBeltBlockEntity;
import net.minecraft.world.level.block.EntityBlock;

public class GoldFilterConveyorBelt extends FilterConveyorBelt{
    public GoldFilterConveyorBelt(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GoldFilterConveyorBeltBlockEntity(pos, state);
    }

    @Override
    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        if (type != ConveyorBelts.GOLD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get()) return null;
        BlockEntityTicker<GoldFilterConveyorBeltBlockEntity> ticker;
        if (world.isClientSide()) {
            ticker = GoldFilterConveyorBeltBlockEntity::clientTick;
        } else {
            ticker = GoldFilterConveyorBeltBlockEntity::serverTick;
        }
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    public void moveEntityOn(Vec3 vector, LivingEntity livingEntity){
    }
}
