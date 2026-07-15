package uk.co.cablepost.conveyorbelts.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltDownBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.SlopedConveyorBeltUpBlockEntity;
import uk.co.cablepost.conveyorbelts.client.ConveyorBeltsClient;

import java.util.Objects;

public class SlopedConveyorBeltDown extends SlopedConveyorBeltUp {
    public SlopedConveyorBeltDown(BlockBehaviour.Properties settings) {
        super(settings);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return getOutlineShape2(state, state.getValue(FACING).getOpposite());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction side = ctx.getClickedFace();
        Player player = ctx.getPlayer();

        if(player == null){
            return this.defaultBlockState();
        }

        boolean sneaking = false;
        if (ctx.getLevel().isClientSide()) {
            sneaking = ConveyorBeltsClient.invertBeltPlacement;
        }
        else{
            Boolean getInv = ConveyorBelts.invertBeltPlacementOfPlayer.get(player.getUUID());
            sneaking = getInv != null && getInv;
        }

        if((side.getStepX() != 0 || side.getStepZ() != 0) && side.getStepY() == 0){
            if(sneaking) {
                return super.getStateForPlacement(ctx).setValue(HALF, DoubleBlockHalf.LOWER);
            }
            else{
                return super.getStateForPlacement(ctx).setValue(HALF, DoubleBlockHalf.UPPER);
            }
        }

        return super.getStateForPlacement(ctx);
    }
}
