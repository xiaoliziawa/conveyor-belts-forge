package uk.co.cablepost.conveyorbelts.robotic_arm.filter;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlock;

public class FilterRoboticArmBlock extends RoboticArmBlock {
    public FilterRoboticArmBlock(Properties settings, boolean skipSetDefaultState) {
        super(settings, skipSetDefaultState);
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        FilterConveyorBeltBlockEntity blockEntity = (FilterConveyorBeltBlockEntity) level.getBlockEntity(pos);

        if(blockEntity == null){
            return 0;
        }

        int i = 0;
        float f = 0.0F;

        ItemStack itemStack = blockEntity.getItem(0);
        if (!itemStack.isEmpty()) {
            f += (float)itemStack.getCount() / (float)Math.min(blockEntity.getMaxStackSize(), itemStack.getMaxStackSize());
            ++i;
        }

        f /= (float)4;
        return Mth.floor(f * 14.0F) + (i > 0 ? 1 : 0);
    }
}
