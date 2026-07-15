package uk.co.cablepost.conveyorbelts.screenHandler;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerInput;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

import java.util.Objects;

public class FilterConveyorBeltScreenHandler extends AbstractContainerMenu {
    public Container inventory;
    public ContainerData containerData;

    //This constructor gets called on the client when the server wants it to open the AbstractContainerMenu,
    //The client will call the other constructor with an empty Container and the AbstractContainerMenu will automatically
    //sync this empty inventory with the inventory on the server.
    public FilterConveyorBeltScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, 6);
    }

    public FilterConveyorBeltScreenHandler(int syncId, Inventory playerInventory, int size) {
        this(syncId, playerInventory, new SimpleContainer(size), new SimpleContainerData(FilterConveyorBeltBlockEntity.PROPERTY_DELEGATE_SIZE));
    }

    //This constructor gets called from the BlockEntity on the server without calling the other constructor first, the server knows the inventory of the container
    //and can therefore directly provide it as an argument. This inventory will then be synced to the client.
    public FilterConveyorBeltScreenHandler(int syncId, Inventory playerInventory, Container inventory, ContainerData containerData) {
        super(ConveyorBelts.FILTER_CONVEYOR_BELT_MENU.get(), syncId);
        checkContainerSize(inventory, 6);
        this.inventory = inventory;
        this.containerData = containerData;
        this.addDataSlots(this.containerData);
        //some Containers do custom logic when a player opens it.
        inventory.startOpen(playerInventory.player);

        //This will place the slot in the correct locations. The slots exist on both server and client!
        //This will not render the background of the slots however, this is the Screens job
        //Our inventory
        this.addSlot(new Slot(inventory, 0, 62 + 18 * 1, 17 + 18 * 2 + 8));
        this.addSlot(new Slot(inventory, 1, 62 + 18 * 1, 17 + 18 * 1 + 8));
        this.addSlot(new Slot(inventory, 2, 62 + 18 *-1, 17 + 18 * 0));
        this.addSlot(new Slot(inventory, 3, 62 + 18 * 3, 17 + 18 * 0));
        this.addSlot(new Slot(inventory, 4, 62 + 18 *-1, 17 + 18 * 1 + 4));
        this.addSlot(new Slot(inventory, 5, 62 + 18 * 3, 17 + 18 * 1 + 4));

        //The player inventory
        for (int m = 0; m < 3; ++m) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + m * 9 + 9, 8 + l * 18, 84 + m * 18));
            }
        }

        //The player Hotbar
        for (int m = 0; m < 9; ++m) {
            this.addSlot(new Slot(playerInventory, m, 8 + m * 18, 142));
        }

    }

    @Override
    public boolean stillValid(Player player) {
        return this.inventory.stillValid(player);
    }

    // Shift + Player Inv Slot
    @Override
    public ItemStack quickMoveStack(Player player, int invSlot) {

        Slot slot = this.slots.get(invSlot);

        if(invSlot == 4 || invSlot == 5){
            ItemStack stack = slot.getItem();
            if(stack.isEmpty()){
                return ItemStack.EMPTY;
            }
            if(ItemFilters.isMarkedFilterItem(stack)){
                return ItemStack.EMPTY;
            }
        }

        ItemStack newStack = ItemStack.EMPTY;
        if (slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();
            if (invSlot < this.inventory.getContainerSize()) {
                if (!this.moveItemStackTo(originalStack, this.inventory.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(originalStack, 0, this.inventory.getContainerSize() - 2, false)) {//-2 so cant go into last 2 filter slots
                return ItemStack.EMPTY;
            }

            if (originalStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return newStack;
    }

    @Override
    public void clicked(int slotIndex, int button, ContainerInput actionType, Player player) {

        boolean doFilterSet = false;

        if(slotIndex == 4 || slotIndex == 5){
            Slot slot = this.slots.get(slotIndex);

            ItemStack oldStack = slot.getItem();
            if(oldStack.isEmpty()){
                doFilterSet = true;
            }
            if(ItemFilters.isMarkedFilterItem(oldStack)){
                doFilterSet = true;
            }
        }

        if(doFilterSet){
            Slot slot = this.slots.get(slotIndex);

            ItemStack newStack = getCarried().copy();

            if(!ItemFilters.IsFilterItem(newStack)) {//Filter items keep their components
                newStack = new ItemStack(newStack.getItem());//Using the item instead of the item stack to show the user this ignores things like damage, stack size and enchants - for non filter items
            }

            ItemFilters.markAsFilterItem(newStack);
            slot.set(newStack);

            slot.setChanged();
        }
        else {
            super.clicked(slotIndex, button, actionType, player);
        }
    }

    public void setOutputDirectionsMode(int outputDirectionsMode){
        this.containerData.set(0, outputDirectionsMode);
    }

    public int getOutputDirectionsMode(){
        return this.containerData.get(0);
    }
}
