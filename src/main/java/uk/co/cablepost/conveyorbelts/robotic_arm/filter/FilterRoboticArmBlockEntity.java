package uk.co.cablepost.conveyorbelts.robotic_arm.filter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.util.GetCanMoveResp;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

public class FilterRoboticArmBlockEntity extends RoboticArmBlockEntity {
    public FilterRoboticArmBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(pos, state, blockEntityType);
        items = NonNullList.withSize(2, ItemStack.EMPTY);
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
        return new FilterRoboticArmScreenHandler(syncId, inv, this, ContainerData);
    }

    @Override
    public boolean canExtractThroughFilter(ItemStack stack) {
        ItemStack filterStack = getItem(1);
        return filterStack.isEmpty() || ItemFilters.Filter(filterStack, stack);
    }

    @Override
    public GetCanMoveResp getCanMove(ItemStack itemStack, Container outputInventory, int[] slots, Direction direction){
        ItemStack filterStack = getItem(1);
        if(!filterStack.isEmpty() && !ItemFilters.Filter(filterStack, itemStack)){
            return new GetCanMoveResp();
        }

        return super.getCanMove(itemStack, outputInventory, slots, direction);
    }
}
