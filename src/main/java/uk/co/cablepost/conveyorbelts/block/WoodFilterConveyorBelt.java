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
import uk.co.cablepost.conveyorbelts.blockEntity.WoodFilterConveyorBeltBlockEntity;
import net.minecraft.world.level.block.EntityBlock;

public class WoodFilterConveyorBelt extends FilterConveyorBelt{
    public WoodFilterConveyorBelt(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WoodFilterConveyorBeltBlockEntity(pos, state);
    }

    @Override
    @Nullable
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        if (type != ConveyorBelts.WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get()) return null;
        BlockEntityTicker<WoodFilterConveyorBeltBlockEntity> ticker;
        if (world.isClientSide()) {
            ticker = WoodFilterConveyorBeltBlockEntity::clientTick;
        } else {
            ticker = WoodFilterConveyorBeltBlockEntity::serverTick;
        }
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    public void moveEntityOn(Vec3 vector, LivingEntity livingEntity){
    }
}
