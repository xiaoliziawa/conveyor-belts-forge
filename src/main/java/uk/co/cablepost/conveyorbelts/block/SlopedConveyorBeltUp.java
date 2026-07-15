package uk.co.cablepost.conveyorbelts.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;

import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.client.ConveyorBeltsClient;

import java.util.Objects;

public class SlopedConveyorBeltUp extends ConveyorBelt {

    public static final EnumProperty<DoubleBlockHalf> HALF;

    static {
        HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    }

    public SlopedConveyorBeltUp(BlockBehaviour.Properties settings) {
        super(settings, true);
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(ENABLED, true)
                        .setValue(FACING, Direction.NORTH)
                        .setValue(HALF, DoubleBlockHalf.LOWER)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);

        builder.add(
                HALF
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return getOutlineShape2(state, state.getValue(FACING));
    }

    public VoxelShape getOutlineShape2(BlockState state, Direction direction) {
        float gradientMul = 1f;

        float step = 0.2f;

        VoxelShape shape = Shapes.empty();

        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);

        if(doubleBlockHalf == DoubleBlockHalf.LOWER) {
            if (direction == Direction.NORTH) {
                for (float i = 0.0f; i < 1.0f; i += step) {
                    shape = Shapes.or(shape, Shapes.box(
                            (double)0.0f,
                            (double)Math.max(0.0f, (1 - i) * gradientMul - 0.1f),
                            (double)i,
                            (double)1.0f,
                            (double)Math.min(((1 - i) + 0.375f) * gradientMul, 1.0f),
                            (double)(i + step)
                    ));
                }
            } else if (direction == Direction.SOUTH) {
                for (float i = 0.0f; i < 1.0f; i += step) {
                    shape = Shapes.or(shape, Shapes.box(
                            (double)0.0f,
                            (double)i * gradientMul,
                            (double)i,
                            (double)1.0f,
                            (double)Math.min((i + 0.375f + 0.1f) * gradientMul, 1.0f),
                            (double)(i + step)
                    ));
                }
            } else if (direction == Direction.EAST) {
                for (float i = 0.0f; i < 1.0f; i += step) {
                    shape = Shapes.or(shape, Shapes.box(
                            (double)i,
                            (double)i * gradientMul,
                            (double)0.0f,
                            (double)(i + step),
                            (double)Math.min((i + 0.375f + 0.1f) * gradientMul, 1.0f),
                            (double)1.0f
                    ));
                }
            } else if (direction == Direction.WEST) {
                for (float i = 0.0f; i < 1.0f; i += step) {
                    shape = Shapes.or(shape, Shapes.box(
                            (double)i,
                            (double)Math.max(0.0f, (1 - i) * gradientMul - 0.1f),
                            (double)0.0f,
                            (double)(i + step),
                            (double)Math.min(((1 - i) + 0.375f) * gradientMul, 1.0f),
                            (double)1.0f
                    ));
                }
            }
        }
        else{
            return switch (direction) {
                case NORTH -> Shapes.box(0.0d, 0.0d, 0.0d, 1.0d, 0.375d, 0.3d);
                case SOUTH -> Shapes.box(0.0d, 0.0d, 0.7d, 1.0d, 0.375d, 1.0d);
                case EAST -> Shapes.box(0.7d, 0.0d, 0.0d, 1.0d, 0.375d, 1.0d);
                case WEST -> Shapes.box(0.0d, 0.0d, 0.0d, 0.3d, 0.375d, 1.0d);
                default -> Shapes.block();
            };
        }

        return shape;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        if(doubleBlockHalf == DoubleBlockHalf.LOWER){
            return RenderShape.MODEL;
        }else{
            return RenderShape.INVISIBLE;
        }
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack itemStack) {
        BlockPos BlockPos = pos.above();
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos = pos.below();
        }
        world.setBlock(
                BlockPos,
                this.defaultBlockState().setValue(
                        HALF,
                        getOtherHalfState(state.getValue(HALF))
                ).setValue(
                        FACING,
                        state.getValue(FACING)
                ),
                Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS
        );
    }

    private static DoubleBlockHalf getOtherHalfState(DoubleBlockHalf half){
        if(half == DoubleBlockHalf.UPPER){
            return DoubleBlockHalf.LOWER;
        }
        return DoubleBlockHalf.UPPER;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockState blockState;
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            blockState = world.getBlockState(pos.below());
        }
        else{
            blockState = world.getBlockState(pos.above());
        }

        if(blockState.is(this)){
            if(blockState.getValue(HALF) != state.getValue(HALF)){
                return super.canSurvive(state, world, pos);
            }
        }

        if(!blockState.isAir()){
            return false;
        }

        return super.canSurvive(state, world, pos);
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        if (!world.isClientSide()) {
            if (player.isCreative()) {
                onBreakInCreative(world, pos, state, player);
            } else {
                Block.dropResources(state, world, pos, null, player, player.getMainHandItem());
            }
        }
        return super.playerWillDestroy(world, pos, state, player);
    }

    protected static void onBreakInCreative(Level world, BlockPos pos, BlockState state, Player player) {
        BlockPos otherPos;
        BlockState blockState;
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);
        if (doubleBlockHalf == DoubleBlockHalf.UPPER && (blockState = world.getBlockState(otherPos = pos.below())).is(state.getBlock()) && blockState.getValue(HALF) == DoubleBlockHalf.LOWER) {
            BlockState blockState2 = blockState.hasProperty(BlockStateProperties.WATERLOGGED) && blockState.getValue(BlockStateProperties.WATERLOGGED) != false ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
            world.setBlock(otherPos, blockState2, Block.UPDATE_NEIGHBORS | Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS);
            world.levelEvent(player, 2001, otherPos, Block.getId(blockState));
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);

        if(neighborState.is(this)) {
            if (
                    (doubleBlockHalf == DoubleBlockHalf.LOWER && direction == Direction.UP) ||
                    (doubleBlockHalf == DoubleBlockHalf.UPPER && direction == Direction.DOWN)
            ) {
                if(state.getValue(FACING) != neighborState.getValue(FACING)) {
                    return state.setValue(FACING, neighborState.getValue(FACING));
                }
            }
        }

        if (!(direction.getAxis() != Direction.Axis.Y || doubleBlockHalf == DoubleBlockHalf.LOWER != (direction == Direction.UP) || neighborState.is(this) && neighborState.getValue(HALF) != doubleBlockHalf)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (doubleBlockHalf == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(world, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, world, ticks, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {
        DoubleBlockHalf doubleBlockHalf = state.getValue(HALF);

        if(doubleBlockHalf == DoubleBlockHalf.LOWER){
            super.stepOn(world, pos, state, entity);
            return;
        }

        boolean bottomHalfEnabled = false;
        try {
            bottomHalfEnabled = world.getBlockState(pos.offset(0, -1, 0)).getValue(ENABLED);
        }
        catch(java.lang.IllegalArgumentException ignored){
        }

        world.setBlock(pos, state.setValue(ENABLED, bottomHalfEnabled), 3);

        super.stepOn(world, pos, state, entity);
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

        if((side.getStepX() != 0 || side.getStepZ() != 0) && side.getStepY() == 0 && sneaking){
            return super.getStateForPlacement(ctx).setValue(HALF, DoubleBlockHalf.UPPER);
        }

        return super.getStateForPlacement(ctx);
    }
}
