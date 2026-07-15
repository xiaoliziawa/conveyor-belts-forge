package uk.co.cablepost.conveyorbelts.robotic_arm.filter;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreenHandler;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

public class FilterRoboticArmScreenHandler extends RoboticArmScreenHandler {
    public FilterRoboticArmScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(2), new SimpleContainerData(RoboticArmBlockEntity.PROPERTY_DELEGATE_SIZE));
    }

    public FilterRoboticArmScreenHandler(int syncId, Inventory playerInventory, Container inventory, ContainerData ContainerData) {
        super(ConveyorBelts.FILTER_ROBOTIC_ARM_MENU.get(), syncId);
        this.inventory = inventory;
        this.ContainerData = ContainerData;
        this.addDataSlots(this.ContainerData);

        inventory.startOpen(playerInventory.player);

        this.addSlot(new Slot(inventory, 0, 80, 35));
        this.addSlot(new Slot(inventory, 1, 34, 35));

        for (int m = 0; m < 3; ++m) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + m * 9 + 9, 8 + l * 18, 84 + m * 18));
            }
        }

        for (int m = 0; m < 9; ++m) {
            this.addSlot(new Slot(playerInventory, m, 8 + m * 18, 142));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {
        if (invSlot == 1) {
            return ItemStack.EMPTY;
        }

        return super.quickMoveStack(player, invSlot);
    }

    @Override
    public void clicked(int slotIndex, int button, ContainerInput actionType, Player player) {

        if(slotIndex == 1){
            Slot slot = this.slots.get(slotIndex);
            ItemStack newStack = getCarried().copy();

            if(!ItemFilters.IsFilterItem(newStack)) {
                newStack = new ItemStack(newStack.getItem());
            }

            ItemFilters.markAsFilterItem(newStack);
            slot.set(newStack);

            slot.setChanged();
            return;
        }

        super.clicked(slotIndex, button, actionType, player);
    }
}
