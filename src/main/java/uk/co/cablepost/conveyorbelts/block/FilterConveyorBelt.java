package uk.co.cablepost.conveyorbelts.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;

public class FilterConveyorBelt extends ConveyorBelt {
    public static final IntegerProperty OUTPUT_MODE = IntegerProperty.create("outputmode", 0, 2);

    public FilterConveyorBelt(BlockBehaviour.Properties settings) {
        super(settings, true);
        this.registerDefaultState(
                this.stateDefinition.any()
                        .setValue(ENABLED, true)
                        .setValue(FACING, Direction.NORTH)
                        .setValue(OUTPUT_MODE, 0)
        );
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(
                ENABLED,
                FACING,
                OUTPUT_MODE
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.box(0.0d, 0.0d, 0.0d, 1.0d, 0.75d, 1.0d);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        FilterConveyorBeltBlockEntity blockEntity = (FilterConveyorBeltBlockEntity) level.getBlockEntity(pos);

        int i = 0;
        float f = 0.0F;

        for(int j = 0; j < 4; ++j) {
            assert blockEntity != null;
            ItemStack itemStack = blockEntity.getItem(j);
            if (!itemStack.isEmpty()) {
                f += (float)itemStack.getCount() / (float)Math.min(blockEntity.getMaxStackSize(), itemStack.getMaxStackSize());
                ++i;
            }
        }

        f /= (float)4;
        return Mth.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }

    @Override
    public void moveEntityOn(Vec3 vector, LivingEntity livingEntity){
    }
}
