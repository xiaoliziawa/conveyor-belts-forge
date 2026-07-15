package uk.co.cablepost.conveyorbelts.util;

import net.minecraft.world.item.ItemStack;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;

public class ItemFilters {
    public static boolean Filter(ItemStack filterStackParam, ItemStack inputStackParam){
        return inputStackParam.getItem().equals(filterStackParam.getItem());
    }

    public static boolean IsFilterItem(ItemStack stack){
        return false;
    }

    public static void markAsFilterItem(ItemStack stack){
        stack.set(ConveyorBelts.IS_FILTER_ITEM.get(), true);
    }

    public static boolean isMarkedFilterItem(ItemStack stack){
        return stack.getOrDefault(ConveyorBelts.IS_FILTER_ITEM.get(), false);
    }
}
