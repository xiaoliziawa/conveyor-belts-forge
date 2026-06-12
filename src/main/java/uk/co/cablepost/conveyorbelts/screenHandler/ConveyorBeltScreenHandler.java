package uk.co.cablepost.conveyorbelts.screenHandler;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.network.chat.Component;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;

public class ConveyorBeltScreenHandler extends AbstractContainerMenu {
    public Container inventory;

    //This constructor gets called on the client when the server wants it to open the AbstractContainerMenu,
    //The client will call the other constructor with an empty Container and the AbstractContainerMenu will automatically
    //sync this empty inventory with the inventory on the server.
    public ConveyorBeltScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, 3);
    }

    public ConveyorBeltScreenHandler(int syncId, Inventory playerInventory, int size) {
        this(syncId, playerInventory, new SimpleContainer(size));
    }

    //This constructor gets called from the BlockEntity on the server without calling the other constructor first, the server knows the inventory of the container
    //and can therefore directly provide it as an argument. This inventory will then be synced to the client.
    public ConveyorBeltScreenHandler(int syncId, Inventory playerInventory, Container inventory) {
        super(ConveyorBelts.CONVEYOR_BELT_MENU.get(), syncId);
        checkContainerSize(inventory, 3);
        this.inventory = inventory;
        //some Containers do custom logic when a player opens it.
        inventory.startOpen(playerInventory.player);

        //This will place the slot in the correct locations for a 3x3 Grid. The slots exist on both server and client!
        //This will not render the background of the slots however, this is the Screens job
        //Our inventory
        for (int i = 0; i < 3; i++) {
            this.addSlot(new Slot(inventory, i, 62 + i * 18, 17 + 18));
        }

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
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);
        if (slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();
            if (invSlot < this.inventory.getContainerSize()) {
                if (!this.moveItemStackTo(originalStack, this.inventory.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(originalStack, 0, this.inventory.getContainerSize(), false)) {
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
}
