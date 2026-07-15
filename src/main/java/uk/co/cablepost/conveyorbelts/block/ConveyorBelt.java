package uk.co.cablepost.conveyorbelts.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.ConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockItem.ConveyorBeltBockItem;
import uk.co.cablepost.conveyorbelts.client.ConveyorBeltsClient;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

public class ConveyorBelt extends BaseEntityBlock {
    public static final MapCodec<ConveyorBelt> CODEC = simpleCodec(properties -> new ConveyorBelt(properties, true));

    public static final BooleanProperty ENABLED;
    public static final EnumProperty<Direction> FACING;

    static {
        ENABLED = BlockStateProperties.ENABLED;
        FACING = BlockStateProperties.HORIZONTAL_FACING;
    }

    @Override
    protected MapCodec<? extends ConveyorBelt> codec() {
        return CODEC;
    }

    public ConveyorBelt(Properties settings, boolean skipSetDefaultState) {
        super(settings);

        if(!skipSetDefaultState){
            return;
        }
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(ENABLED, true)
                        .setValue(FACING, Direction.NORTH)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ENABLED, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction facing = ctx.getHorizontalDirection().getOpposite();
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

        if(sneaking){
            facing = facing.getOpposite();
        }

        return this.defaultBlockState()
                .setValue(ENABLED, !ctx.getLevel().hasNeighborSignal(ctx.getClickedPos()))
                .setValue(FACING, facing);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return Shapes.box(0.0f, 0.0f, 0.0f, 1.0f, 0.375f, 1.0f);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos, Direction direction) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(world.getBlockEntity(pos));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if(player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ConveyorBeltBockItem || player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof ConveyorBeltBockItem){
            player.sendOverlayMessage(Component.translatable("text.conveyorbelts.belt_place_on_belt.message").withStyle(ChatFormatting.GRAY));

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!world.isClientSide()) {
            MenuProvider screenHandlerFactory = state.getMenuProvider(world, pos);

            if (screenHandlerFactory != null) {
                player.openMenu(screenHandlerFactory);
            }
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean moved) {
        if (!oldState.is(state.getBlock())) {
            this.updateEnabled(world, pos, state);
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, @Nullable Orientation orientation, boolean isMoving) {
        this.updateEnabled(world, pos, state);
    }

    private void updateEnabled(Level world, BlockPos pos, BlockState state) {
        boolean bl = !world.hasNeighborSignal(pos);
        if (bl != state.getValue(ENABLED)) {
            world.setBlock(pos, state.setValue(ENABLED, bl), 2);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public void stepOn(Level world, BlockPos pos, BlockState state, Entity entity) {

        if(!state.getValue(ConveyorBelt.ENABLED)){
            return;
        }

        if(entity instanceof LivingEntity){
            LivingEntity le = (LivingEntity)entity;
            if(!le.isShiftKeyDown()) {
                Direction direction = state.getValue(ConveyorBelt.FACING);
                moveEntityOn(direction.getUnitVec3(), le);
            }
        }

        super.stepOn(world, pos, state, entity);
    }

    public void moveEntityOn(Vec3 vector, LivingEntity livingEntity){
        vector = vector.scale(1.5f);
        moveEntityOn2(vector, livingEntity);
    }

    public void moveEntityOn2(Vec3 vector, LivingEntity livingEntity){
        livingEntity.push(vector.x(), vector.y(), vector.z());
    }

    public Identifier getNextCycleBeltType(){
        return null;
    }
}
