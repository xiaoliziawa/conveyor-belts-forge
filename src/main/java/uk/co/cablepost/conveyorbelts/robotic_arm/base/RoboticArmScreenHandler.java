package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;

public class RoboticArmScreenHandler extends AbstractContainerMenu {
    public Container inventory;
    public ContainerData ContainerData;

    public RoboticArmScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(1), new SimpleContainerData(RoboticArmBlockEntity.PROPERTY_DELEGATE_SIZE));
    }

    public RoboticArmScreenHandler(@Nullable MenuType<?> type, int syncId){
        super(type, syncId);
    }

    public RoboticArmScreenHandler(int syncId, Inventory playerInventory, Container inventory, ContainerData ContainerData) {
        super(ConveyorBelts.ROBOTIC_ARM_MENU.get(), syncId);
        this.inventory = inventory;
        this.ContainerData = ContainerData;
        this.addDataSlots(this.ContainerData);

        inventory.startOpen(playerInventory.player);

        this.addSlot(new Slot(inventory, 0, 80, 35));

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
    public boolean stillValid(Player player) {
        return this.inventory.stillValid(player);
    }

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
            } else if (!this.moveItemStackTo(originalStack, 0, 1, false)) {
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

    public int getSelectedInsertMode(){
        return this.ContainerData.get(0);
    }

    public void setSelectedInsertMode(int insertMode){
        this.ContainerData.set(0, insertMode);
    }
}
