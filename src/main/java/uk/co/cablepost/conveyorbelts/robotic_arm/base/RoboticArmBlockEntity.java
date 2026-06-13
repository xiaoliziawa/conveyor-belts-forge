package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.blockEntity.ConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.util.GetCanMoveResp;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

import java.util.stream.IntStream;

public class RoboticArmBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer, Container {
    public NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    public int movementProgress = 0;
    public int maxMovementProgress = 1000;
    public int maxStackSize = 1;
    public boolean actuallyHoldingItem = false;

    public int insertMode = 0;

    public static int INSERT_MODE_NONE = -1;
    public static int INSERT_MODE_SIDE = 0;
    public static int INSERT_MODE_TOP = 1;
    public static int INSERT_MODE_SIDE_TOP = 2;

    public RoboticArmBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(blockEntityType, pos, state);
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {

        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("MovementProgress", movementProgress);
        tag.putBoolean("ActuallyHoldingItem", actuallyHoldingItem);

        tag.putInt("InsertMode", insertMode);

        super.saveAdditional(tag, registries);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        ContainerHelper.loadAllItems(tag, items, registries);
        movementProgress = tag.getInt("MovementProgress");
        actuallyHoldingItem = tag.getBoolean("ActuallyHoldingItem");

        insertMode = tag.getInt("InsertMode");
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    public static int PROPERTY_DELEGATE_SIZE = 1;

    protected final ContainerData ContainerData = new ContainerData(){
        @Override
        public int get(int index) {
            if (index == 0) {
                return insertMode;
            }
            return 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                insertMode = value;
            }
        }

        @Override
        public int getCount() {
            return PROPERTY_DELEGATE_SIZE;
        }
    };

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
        return new RoboticArmScreenHandler(syncId, inv, this, ContainerData);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, RoboticArmBlockEntity blockEntity) {

        if(!state.getValue(RoboticArmBlock.ENABLED)){
            return;
        }

        if(blockEntity.movementProgress >= 1 && blockEntity.movementProgress < blockEntity.maxMovementProgress){
            blockEntity.movementProgress ++;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RoboticArmBlockEntity blockEntity) {
        if(!state.getValue(RoboticArmBlock.ENABLED)){
            return;
        }

        boolean toMarkDirty = false;

        if(blockEntity.movementProgress < blockEntity.maxMovementProgress){
            blockEntity.movementProgress ++;
            if(blockEntity.movementProgress == 1){
                toMarkDirty = true;
            }
        }

        if(blockEntity.movementProgress >= blockEntity.maxMovementProgress) {
            ItemStack itemStack = blockEntity.getItem(0);

            Container outputInventory = HopperBlockEntity.getContainerAt(level, pos.relative(state.getValue(RoboticArmBlock.FACING)));

            BlockPos outputPos = pos.relative(state.getValue(RoboticArmBlock.FACING));
            IItemHandler outputItemHandler = null;
            if (level.getBlockEntity(outputPos) != null && blockEntity.insertMode != RoboticArmBlockEntity.INSERT_MODE_NONE) {
                Direction outputDir = state.getValue(RoboticArmBlock.FACING).getOpposite();
                if (blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE || blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE_TOP) {
                    outputItemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, outputPos, outputDir);
                }
                if (outputItemHandler == null && (blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_TOP || blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE_TOP)) {
                    outputItemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, outputPos, Direction.UP);
                }
            }

            int[] outputAvailableSlots = new int[0];
            int[] outputAvailableSlotsFallback = new int[0];

            Direction insertDirection = state.getValue(RoboticArmBlock.FACING).getOpposite();
            Direction fallbackInsertDirection = Direction.UP;

            if(outputInventory != null) {
                if (outputInventory instanceof WorldlyContainer si) {
                    if(blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE || blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE_TOP) {
                        outputAvailableSlots = si.getSlotsForFace(state.getValue(RoboticArmBlock.FACING).getOpposite());
                    }
                    if(blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_TOP || blockEntity.insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE_TOP) {
                        outputAvailableSlotsFallback = si.getSlotsForFace(Direction.UP);
                    }

                    if(outputInventory instanceof ConveyorBeltBlockEntity && !(outputInventory instanceof FilterConveyorBeltBlockEntity)){
                        outputAvailableSlots = new int[0];
                        outputAvailableSlotsFallback = new int[]{1};
                    }
                }
                else{
                    if(blockEntity.insertMode != RoboticArmBlockEntity.INSERT_MODE_NONE) {
                        outputAvailableSlots = IntStream.range(0, outputInventory.getContainerSize()).toArray();
                    }
                }
            }

            if (itemStack.isEmpty()) {
                BlockPos inputPos = pos.relative(state.getValue(RoboticArmBlock.FACING).getOpposite());
                boolean extracted = false;

                IItemHandler inputItemHandler = null;
                if (level.getBlockEntity(inputPos) != null) {
                    Direction inputSide = state.getValue(RoboticArmBlock.FACING);
                    inputItemHandler = level.getCapability(Capabilities.ItemHandler.BLOCK, inputPos, inputSide);
                }

                if (inputItemHandler != null) {
                    for (int slot = 0; slot < inputItemHandler.getSlots() && !extracted; slot++) {
                        ItemStack stackInSlot = inputItemHandler.getStackInSlot(slot);
                        if (stackInSlot.isEmpty()) continue;

                        ItemStack simulateExtract = inputItemHandler.extractItem(slot, blockEntity.maxStackSize, true);
                        if (simulateExtract.isEmpty()) continue;

                        if (!blockEntity.canExtractThroughFilter(simulateExtract)) continue;

                        int canMove = 0;
                        if (outputItemHandler != null) {
                            ItemStack remaining = ItemHandlerHelper.insertItemStacked(outputItemHandler, simulateExtract.copy(), true);
                            canMove = simulateExtract.getCount() - remaining.getCount();
                        }
                        if (canMove == 0 && outputInventory != null) {
                            GetCanMoveResp canMoveResp = blockEntity.getCanMoveMultiple(simulateExtract, outputInventory, outputAvailableSlots, outputAvailableSlotsFallback, insertDirection, fallbackInsertDirection);
                            if (canMoveResp.canMove > 0) {
                                canMove = Math.min(canMoveResp.canMove, blockEntity.maxStackSize);
                            }
                        }

                        if (canMove > 0) {
                            ItemStack extractedStack = inputItemHandler.extractItem(slot, canMove, false);
                            if (!extractedStack.isEmpty()) {
                                blockEntity.setItem(0, extractedStack);
                                toMarkDirty = true;
                                extracted = true;
                            }
                        }
                    }
                }

                if (!extracted) {
                    Container inputInventory = HopperBlockEntity.getContainerAt(level, inputPos);

                    if (inputInventory != null) {
                        int[] inputAvailableSlots = IntStream.range(0, inputInventory.getContainerSize()).toArray();
                        if (inputInventory instanceof WorldlyContainer si) {
                            inputAvailableSlots = si.getSlotsForFace(Direction.DOWN);
                        }

                        for (int slot : inputAvailableSlots) {
                            ItemStack itemStackToExtract = inputInventory.getItem(slot);
                            if (itemStackToExtract.isEmpty()) {
                                continue;
                            }

                            if (!blockEntity.canExtractThroughFilter(itemStackToExtract)) continue;

                            if (inputInventory instanceof WorldlyContainer sidedInputInventory) {
                                if (!sidedInputInventory.canTakeItemThroughFace(slot, itemStackToExtract, Direction.DOWN)) {
                                    continue;
                                }
                            }

                            int canMove = 0;

                            if (outputItemHandler != null) {
                                ItemStack copyStack = itemStackToExtract.copy();
                                copyStack.setCount(Math.min(copyStack.getCount(), blockEntity.maxStackSize));
                                ItemStack simulatedRemaining = ItemHandlerHelper.insertItemStacked(outputItemHandler, copyStack, true);
                                canMove = copyStack.getCount() - simulatedRemaining.getCount();
                            }

                            if (canMove == 0 && outputInventory != null) {
                                GetCanMoveResp canMoveResp = blockEntity.getCanMoveMultiple(itemStackToExtract, outputInventory, outputAvailableSlots, outputAvailableSlotsFallback, insertDirection, fallbackInsertDirection);
                                if (canMoveResp.canMove > 0) {
                                    canMove = Math.min(canMoveResp.canMove, blockEntity.maxStackSize);
                                }
                            }

                            if (canMove > 0) {
                                ItemStack itemStackTaken = itemStackToExtract.copy();
                                itemStackTaken.setCount(canMove);

                                blockEntity.setItem(0, itemStackTaken);
                                inputInventory.removeItem(slot, canMove);
                                inputInventory.setChanged();
                                toMarkDirty = true;
                                break;
                            }
                        }
                    }
                }
            } else {
                boolean inserted = false;

                if (outputItemHandler != null) {
                    ItemStack remaining = ItemHandlerHelper.insertItemStacked(outputItemHandler, itemStack.copy(), false);
                    int insertedCount = itemStack.getCount() - remaining.getCount();
                    if (insertedCount > 0) {
                        blockEntity.removeItem(0, insertedCount);
                        toMarkDirty = true;
                        inserted = true;
                    }
                }

                if (!inserted && outputInventory != null) {
                    GetCanMoveResp canMove = blockEntity.getCanMoveMultiple(itemStack, outputInventory, outputAvailableSlots, outputAvailableSlotsFallback, insertDirection, fallbackInsertDirection);

                    if (canMove.canMove > 0) {
                        canMove.canMove = Math.min(canMove.canMove, blockEntity.maxStackSize);

                        ItemStack insertedStack = canMove.itemStackToInsertOn.isEmpty() ? itemStack.copy() : canMove.itemStackToInsertOn.copy();
                        if (!canMove.itemStackToInsertOn.isEmpty()) {
                            insertedStack.setCount(insertedStack.getCount() + canMove.canMove);
                        }
                        else{
                            insertedStack.setCount(canMove.canMove);
                        }
                        outputInventory.setItem(canMove.slot, insertedStack);
                        blockEntity.removeItem(0, canMove.canMove);
                        outputInventory.setChanged();
                        toMarkDirty = true;
                    }
                }
            }
        }

        if(toMarkDirty){
            blockEntity.setChanged();
        }
    }

    public boolean canExtractThroughFilter(ItemStack stack) {
        return true;
    }

    public GetCanMoveResp getCanMoveMultiple(
            ItemStack itemStack,
            Container outputInventory,
            int[] outputAvailableSlots,
            int[] outputAvailableSlotsFallback,
            Direction insertDirection,
            Direction fallbackInsertDirection
    ){
        GetCanMoveResp canMove = getCanMove(itemStack, outputInventory, outputAvailableSlots, insertDirection);

        if(canMove.canMove > 0){
            return canMove;
        }

        return getCanMove(itemStack, outputInventory, outputAvailableSlotsFallback, fallbackInsertDirection);
    }

    public GetCanMoveResp getCanMove(ItemStack itemStack, Container outputInventory, int[] slots, Direction direction){

        if(itemStack.isEmpty()){
            return new GetCanMoveResp();
        }

        if (outputInventory == null) {
            return new GetCanMoveResp();
        }

        for (int slot : slots) {
            ItemStack itemStackToInsertOn = outputInventory.getItem(slot);
            if (outputInventory instanceof WorldlyContainer sidedInputInventory) {
                if (!sidedInputInventory.canPlaceItemThroughFace(slot, itemStack, direction)) {
                    continue;
                }
            }
            if (!itemStackToInsertOn.isEmpty() && !ItemStack.isSameItemSameComponents(itemStack, itemStackToInsertOn)) {
                continue;
            }
            int canMove = itemStackToInsertOn.isEmpty() ? itemStack.getMaxStackSize() : itemStackToInsertOn.getMaxStackSize() - itemStackToInsertOn.getCount();

            if (canMove == 0) {
                continue;
            }

            canMove = Math.min(canMove, itemStack.getCount());

            return new GetCanMoveResp(canMove, itemStackToInsertOn, slot);
        }

        return new GetCanMoveResp();
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        if(slot >= 1) {
            ItemStack stack = items.get(slot);

            if(stack.isEmpty()){
                return stack;
            }

            if(ItemFilters.isMarkedFilterItem(stack)){
                StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
                StackTraceElement calling = stackTraceElements[2];
                String callingClass = calling.getClassName();
                if(callingClass.equals("dan200.computercraft.shared.util.ItemStorage$InventoryWrapper")) {
                    return ItemStack.EMPTY;
                }
            }
        }

        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if(amount == 0){
            return ItemStack.EMPTY;
        }

        if(amount == items.get(slot).getCount()){
            return removeItemNoUpdate(slot);
        }

        ItemStack toRet = items.get(slot).copy();
        items.get(slot).shrink(amount);
        toRet.setCount(amount);

        movementProgress = maxMovementProgress - 1;

        return toRet;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack toRet = items.get(slot).copy();
        items.set(slot, ItemStack.EMPTY);

        movementProgress = 0;

        return toRet;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);

        movementProgress = 0;
    }

    @Override
    public void setChanged() {

        boolean isServer = this.hasLevel() && !this.level.isClientSide();

        if(isServer){
            actuallyHoldingItem = !getItem(0).isEmpty();
        }

        super.setChanged();

        if(isServer) {
            ((ServerLevel) this.level).getChunkSource().blockChanged(this.worldPosition);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[]{0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        return slot == 0 && movementProgress >= maxMovementProgress;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot == 0 && movementProgress >= maxMovementProgress;
    }

    @Override
    public void clearContent() {
        items.clear();
    }
}
