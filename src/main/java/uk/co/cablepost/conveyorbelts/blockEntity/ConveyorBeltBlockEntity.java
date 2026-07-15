package uk.co.cablepost.conveyorbelts.blockEntity;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.SlopedConveyorBeltUp;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;
import uk.co.cablepost.conveyorbelts.network.ConveyorBeltsNetworking;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

import java.util.Objects;
import java.util.stream.LongStream;

public class ConveyorBeltBlockEntity extends BlockEntity implements MenuProvider, WorldlyContainer, Container {

    public NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);

    public int transferCooldown = 30;
    public int moveToCenterSpeed = 2;
    public int[] transferCooldownCounter = new int[getContainerSize()];
    public int[] transferCooldownCounterLastTick = new int[10];
    public int[] transferSidewaysOffset = new int[getContainerSize()];
    public int[] slotActuallyHasItem = new int[getContainerSize()];

    public int[] sideTransferAttempts = new int[2];
    public long[] sideTransferLatestAttempt = new long[3];

    public ConveyorBeltBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(blockEntityType, pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level == null) {
            return;
        }

        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (!ItemFilters.isMarkedFilterItem(stack)) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
            items.set(slot, ItemStack.EMPTY);
        }
        level.updateNeighbourForOutputSignal(pos, state.getBlock());
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        ContainerHelper.saveAllItems(output, items, true);
        output.putIntArray("TransferCooldownCounter", transferCooldownCounter);
        output.putIntArray("TransferSidewaysOffset", transferSidewaysOffset);
        output.putIntArray("SlotActuallyHasItem", slotActuallyHasItem);
        output.putIntArray("SideTransferAttempts", sideTransferAttempts);
        output.store("SideTransferLatestAttempt", Codec.LONG_STREAM, LongStream.of(sideTransferLatestAttempt));
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, items);
        transferCooldownCounter = input.getIntArray("TransferCooldownCounter").orElse(transferCooldownCounter);
        transferSidewaysOffset = input.getIntArray("TransferSidewaysOffset").orElse(transferSidewaysOffset);
        slotActuallyHasItem = input.getIntArray("SlotActuallyHasItem").orElse(slotActuallyHasItem);
        sideTransferAttempts = input.getIntArray("SideTransferAttempts").orElse(sideTransferAttempts);
        sideTransferLatestAttempt = input.read("SideTransferLatestAttempt", Codec.LONG_STREAM)
                .map(LongStream::toArray)
                .orElse(sideTransferLatestAttempt);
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

    @Override
    public void onDataPacket(Connection net, ValueInput input) {
        this.loadWithComponents(input);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
        //We provide *this* to the AbstractContainerMenu as our class Implements Container
        //Only the Server has the Inventory at the start, this will be synced to the client in the AbstractContainerMenu
        return new ConveyorBeltScreenHandler(syncId, inv, this);
    }

    public boolean canMoveToSlot(int slot){
        if(slot == 4 || slot == 5){
            return false;//for filter
        }
        return getItem(slot).isEmpty() && (slot == 0 || getItem(slot -1 ).isEmpty()) && (transferCooldownCounter[slot] >= (transferCooldown / 2) || transferCooldown < 4);
    }

    public boolean canMoveHereFromSide(Level world, int sideIndex){

        if(sideIndex == 2){
            sideTransferLatestAttempt[2] = world.getGameTime();//sideTransferLatestAttempt[2] is top side
            return canMoveToSlot(1);
        }

        sideTransferAttempts[sideIndex] += 1;
        sideTransferLatestAttempt[sideIndex] = world.getGameTime();

        if(sideTransferLatestAttempt[1 - sideIndex] < (world.getGameTime() - 1)){//if last attempt on other side was more than a second ago, assume no longer trying
            sideTransferAttempts[1 - sideIndex] = 0;
        }

        if(!(sideTransferLatestAttempt[2] < (world.getGameTime() - 1))){
            return false;//hopper above trying to get in - takes priority
        }

        if(!canMoveToSlot(1)){
            return false;//slot behind target belt trying to get in - takes priority
        }

        return sideTransferAttempts[sideIndex] > sideTransferAttempts[1 - sideIndex];//can go if this side has been trying for longer then the other
    }

    public boolean moveToNextBelt(Direction direction, int fromSlot, ConveyorBeltBlockEntity conveyorBlockEntityInfront){
        if(conveyorBlockEntityInfront == null){
            return false;
        }

        if(!conveyorBlockEntityInfront.getBlockState().getValue(ConveyorBelt.ENABLED)){
            return false;
        }

        if(conveyorBlockEntityInfront instanceof SlopedConveyorBeltUpBlockEntity){
            if(direction != conveyorBlockEntityInfront.getBlockState().getValue(ConveyorBelt.FACING)) {
                return false;
            }

            if(!((SlopedConveyorBeltUpBlockEntity)conveyorBlockEntityInfront).copiedItemsFromBelowIfTop && conveyorBlockEntityInfront.getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER){
                return false;//Prevents any items going into the top inventory before it is overwritten by the bottom one
            }

            if(!(conveyorBlockEntityInfront instanceof SlopedConveyorBeltDownBlockEntity) && conveyorBlockEntityInfront.getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.UPPER){
                return false;
            }
        }

        Direction directionOfBeltInfront = conveyorBlockEntityInfront.level.getBlockState(conveyorBlockEntityInfront.worldPosition).getValue(ConveyorBelt.FACING);

        if(
                conveyorBlockEntityInfront instanceof SlopedConveyorBeltDownBlockEntity &&
                directionOfBeltInfront == direction &&
                conveyorBlockEntityInfront.getBlockState().getValue(SlopedConveyorBeltUp.HALF) == DoubleBlockHalf.LOWER
        ){
            return false;
        }

        if(directionOfBeltInfront.getOpposite() == direction){
            //belts are facing towards each-over, item can move
            return false;
        }

        if(conveyorBlockEntityInfront instanceof FilterConveyorBeltBlockEntity && directionOfBeltInfront != direction){
            //output of filter belt is facing towards this, can't move
            return false;
        }

        int newOffset = transferSidewaysOffset[fromSlot];
        int newSlot = 0;
        int sideIndex = -1;
        boolean canMove = true;

        if(direction.getClockWise() == directionOfBeltInfront){
            newOffset = 50;
            newSlot = 1;
            sideIndex = 0;
        }

        if(direction.getCounterClockWise() == directionOfBeltInfront){
            newOffset = -50;
            newSlot = 1;
            sideIndex = 1;
        }

        if(sideIndex != -1){
            if(!conveyorBlockEntityInfront.canMoveHereFromSide(conveyorBlockEntityInfront.getLevel(), sideIndex)){
                canMove = false;
            }
        }

        if(conveyorBlockEntityInfront.slotActuallyHasItem[newSlot] > 0){
            return false;//Adds a tiny gap between items which prevents some strange behaviour where the cool-downs arnt reset on downward sloping belts when items are in a constant stream.
        }

        if(!canMove){
            return false;
        }

        //move item there
        if(!transferToEmpty(this, fromSlot, conveyorBlockEntityInfront, newSlot)){
            return false;
        }

        if(sideIndex == 0 || sideIndex == 1){
            //going onto left or right side of next belt, cooldown is halved as will be joining halfway into the second slot
            conveyorBlockEntityInfront.transferCooldownCounter[newSlot] = (int)((float)conveyorBlockEntityInfront.transferCooldown * 0.5);
        }
        else{
            //going onto beck of next belt
            conveyorBlockEntityInfront.transferCooldownCounter[newSlot] = conveyorBlockEntityInfront.transferCooldown;
        }

        conveyorBlockEntityInfront.transferSidewaysOffset[newSlot] = newOffset;

        setChanged();
        conveyorBlockEntityInfront.setChanged();

        return true;
    }

    public final boolean moveToNextBelt(Direction direction, int fromSlot){
        ConveyorBeltBlockEntity conveyorBlockEntityInfront = getConveyorBlockEntityAt(this.getLevel(), this.worldPosition.relative(direction));

        return moveToNextBelt(direction, fromSlot, conveyorBlockEntityInfront);
    }

    public void resetCooldowns(int slot){
        transferCooldownCounter[slot] = transferCooldown;
        transferSidewaysOffset[slot] = 0;
    }

    public void updateCooldowns(int slot){
        transferCooldownCounter[slot] -= 1;

        if (transferCooldownCounter[slot] <= 0) {
            transferCooldownCounter[slot] = 0;
        }

        if(Math.abs(transferSidewaysOffset[slot]) < moveToCenterSpeed){
            transferSidewaysOffset[slot] = 0;
        }
        else if(transferSidewaysOffset[slot] > 0){
            transferSidewaysOffset[slot] -= moveToCenterSpeed;
        }
        else if(transferSidewaysOffset[slot] < 0){
            transferSidewaysOffset[slot] += moveToCenterSpeed;
        }
    }

    public static void clientTick(Level world, BlockPos pos, BlockState state, ConveyorBeltBlockEntity blockEntity) {
        if (!state.getValue(ConveyorBelt.ENABLED)) {
            return;
        }

        for (int i = 0; i < 3; i++) {
            blockEntity.updateCooldowns(i);
        }
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, ConveyorBeltBlockEntity blockEntity) {
        if(!state.getValue(ConveyorBelt.ENABLED)){
            blockEntity.updateSlotActuallyEmptyHack();
            return;
        }

        for(int i = 0; i < 3; i++) {
            if(blockEntity.getItem(i).isEmpty()){
                //if empty slot, reset cool-downs
                blockEntity.resetCooldowns(i);
                continue;
            }

            blockEntity.updateCooldowns(i);

            //if cool-down has run down, meaning item can goto next slot
            if (blockEntity.transferCooldownCounter[i] <= 0) {
                blockEntity.transferCooldownCounter[i] = 0;

                if(i == 2){
                    //if last slot in belt, will goto next belt
                    Direction direction = state.getValue(ConveyorBelt.FACING);
                    blockEntity.moveToNextBelt(direction, i);
                }
                else {
                    //else, moving from one slot to another within this belt

                    if(transferToEmpty(blockEntity, i, blockEntity, i + 1)){
                        blockEntity.transferCooldownCounter[i + 1] = blockEntity.transferCooldown;
                        blockEntity.transferSidewaysOffset[i + 1] = blockEntity.transferSidewaysOffset[i];
                        blockEntity.setChanged();
                    }
                }
            }
        }

        blockEntity.updateSlotActuallyEmptyHack();
    }

    public static boolean transferToEmpty(Container from, int fromSlot, Container to, int toSlot) {
        if (!from.getItem(fromSlot).isEmpty() && to.getItem(toSlot).isEmpty()) {

            ItemStack toMove = from.removeItemNoUpdate(fromSlot);
            to.setItem(toSlot, toMove);

            return true;
        }

        return false;
    }

    @Nullable
    public static ConveyorBeltBlockEntity getConveyorBlockEntityAt(Level world, BlockPos pos) {
        ConveyorBeltBlockEntity inventory = null;
        BlockState blockState = world.getBlockState(pos);
        if(blockState.hasBlockEntity()){
            Block block = blockState.getBlock();
            if (/*block instanceof InventoryProvider && */block instanceof ConveyorBelt) {
                BlockEntity blockEntity = world.getBlockEntity(pos);
                inventory = (ConveyorBeltBlockEntity)blockEntity;
            }
        }

        return inventory;
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for(int i = 0; i < items.size(); i++){
            if(!items.get(i).isEmpty()){
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        if(slot >= 4) {
            ItemStack stack = items.get(slot);

            if(stack.isEmpty()){
                return stack;
            }

            //VERY hacky
            if(ItemFilters.isMarkedFilterItem(stack)){
                StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
                StackTraceElement calling = stackTraceElements[2];
                String callingClass = calling.getClassName();
                //String callingMethod = calling.getMethodName();
                if(callingClass.equals("dan200.computercraft.shared.util.ItemStorage$InventoryWrapper")) {
                    //System.out.println(callingMethod);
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

        //updateSlotActuallyEmptyHack();
        return toRet;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack toRet = items.get(slot).copy();
        items.set(slot, ItemStack.EMPTY);

        //updateSlotActuallyEmptyHack();
        return toRet;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);

        //updateSlotActuallyEmptyHack();
    }

    public void updateSlotActuallyEmptyHack(){
        int[] slotActuallyHasItemBefore = slotActuallyHasItem.clone();

        Boolean needToUpdate = false;
        for(int i = 0; i < Math.min(slotActuallyHasItem.length, 4); i++){
            slotActuallyHasItem[i] = getItem(i).isEmpty() ? slotActuallyHasItem[i] - 1 : 2;
            if(slotActuallyHasItem[i] < 0){
                slotActuallyHasItem[i] = 0;
            }
            if(
                    slotActuallyHasItem[i] != slotActuallyHasItemBefore[i]// ||
                    //transferCooldownCounter[i] != transferCooldownCounterLastTick[i]
            ){
                needToUpdate = true;
            }
        }

        if(needToUpdate){
            setChanged();
        }

        transferCooldownCounterLastTick = transferCooldownCounter.clone();
    }

    @Override
    public void setChanged() {
        super.setChanged();

        if (this.hasLevel() && this.getLevel() instanceof ServerLevel serverLevel) {
            ConveyorBeltsNetworking.sendBeltDataSync(serverLevel, this.worldPosition);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        // Just return an array of all slots
        int[] result = new int[items.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = i;
        }

        return result;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        Direction facing = getBlockState().getValue(ConveyorBelt.FACING);

        if(!getBlockState().getValue(ConveyorBelt.ENABLED)){
            return false;
        }

        if(facing.getOpposite() == dir){
            return slot == 0 && canMoveToSlot(0);
        }

        if(slot != 1){
            return false;
        }

        if(dir == Direction.UP){
            return slot == 1 && canMoveHereFromSide(Objects.requireNonNull(getLevel()), 2);
        }

        int sideIndex = -1;

        if(facing.getCounterClockWise() == dir){
            sideIndex = 0;
        }

        if(facing.getClockWise() == dir){
            sideIndex = 1;
        }

        if(sideIndex != -1){
            return slot == 1 && canMoveHereFromSide(Objects.requireNonNull(getLevel()), sideIndex);
        }

        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return true;
    }

    public BlockPos getPos(){
        return getBlockPos();
    }

    @Override
    public void clearContent() {
        items.clear();
    }
}
