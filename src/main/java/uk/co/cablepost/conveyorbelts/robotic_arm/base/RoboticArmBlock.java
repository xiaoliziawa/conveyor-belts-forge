package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

public class RoboticArmBlock extends BaseEntityBlock {
    public static final MapCodec<RoboticArmBlock> CODEC = simpleCodec(properties -> new RoboticArmBlock(properties, true));

    public static final BooleanProperty ENABLED;
    public static final DirectionProperty FACING;

    static {
        ENABLED = BlockStateProperties.ENABLED;
        FACING = BlockStateProperties.HORIZONTAL_FACING;
    }

    @Override
    protected MapCodec<? extends RoboticArmBlock> codec() {
        return CODEC;
    }

    public RoboticArmBlock(Properties properties, boolean skipSetDefaultState) {
        super(properties);

        if(!skipSetDefaultState){
            return;
        }
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(ENABLED, true)
                        .setValue(FACING, Direction.NORTH)
        );
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(
                ENABLED,
                FACING
        );
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
        Player player = ctx.getPlayer();

        if(player == null){
            return this.defaultBlockState();
        }

        boolean sneaking = false;

        if(!sneaking){
            facing = facing.getOpposite();
        }

        return this.defaultBlockState()
                .setValue(ENABLED, !ctx.getLevel().hasNeighborSignal(ctx.getClickedPos()))
                .setValue(FACING, facing)
        ;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.or(
                Shapes.box(0.0d, 0.0d, 0.0d, 1.0d, 0.0625d, 1.0d),
                Shapes.box(0.35d, 0.0625d, 0.35d, 0.65d, 0.3625d, 0.65d)
        );
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (state.getBlock() != newState.getBlock()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof RoboticArmBlockEntity roboticArmBlockEntity) {
                for(int i = 0; i < roboticArmBlockEntity.getContainerSize(); ++i) {
                    ItemStack stack = roboticArmBlockEntity.getItem(i);

                    if(!ItemFilters.isMarkedFilterItem(stack)){
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                    }
                }

                level.updateNeighbourForOutputSignal(pos,this);
            }
            super.onRemove(state, level, pos, newState, moved);
        }
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            MenuProvider screenHandlerFactory = state.getMenuProvider(level, pos);

            if (screenHandlerFactory != null) {
                player.openMenu(screenHandlerFactory);
            }
        }

        return InteractionResult.SUCCESS;
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean notify) {
        if (!oldState.is(state.getBlock())) {
            this.updateEnabled(level, pos, state);
        }
    }

    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean notify) {
        this.updateEnabled(level, pos, state);
    }

    private void updateEnabled(Level level, BlockPos pos, BlockState state) {
        boolean bl = !level.hasNeighborSignal(pos);
        if (bl != state.getValue(ENABLED)) {
            level.setBlock(pos, state.setValue(ENABLED, bl), 2);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }
}
