package uk.co.cablepost.conveyorbelts.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.GoldSlopedConveyorBeltUpBlockEntity;
import net.minecraft.world.level.block.EntityBlock;

public class GoldSlopedConveyorBeltUp extends SlopedConveyorBeltUp {
    public GoldSlopedConveyorBeltUp(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GoldSlopedConveyorBeltUpBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        if (type != ConveyorBelts.GOLD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY.get()) return null;
        BlockEntityTicker<GoldSlopedConveyorBeltUpBlockEntity> ticker;
        if (world.isClientSide) {
            ticker = GoldSlopedConveyorBeltUpBlockEntity::clientTick;
        } else {
            ticker = GoldSlopedConveyorBeltUpBlockEntity::serverTick;
        }
        return (BlockEntityTicker<T>) ticker;
    }

    @Override
    public void moveEntityOn(Vec3 vector, LivingEntity livingEntity){
        vector = vector.scale(ConveyorBelts.GOLD_ENTITY_MOVE_SPEED);
        moveEntityOn2(vector, livingEntity);
    }

    public ResourceLocation getNextCycleBeltType(){
        return ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "gold_sloped_conveyor_belt_down");
    }
}
