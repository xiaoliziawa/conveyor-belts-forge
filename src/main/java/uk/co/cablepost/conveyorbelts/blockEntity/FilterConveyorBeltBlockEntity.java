package uk.co.cablepost.conveyorbelts.blockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.block.FilterConveyorBelt;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;
import uk.co.cablepost.conveyorbelts.util.ItemFilters;

import java.util.Objects;

public class FilterConveyorBeltBlockEntity extends ConveyorBeltBlockEntity {

    public int lastRoundRobinOutDir = 0;

    public int outputMode = 0;
    public static int OUTPUT_MODE_NORMAL = 0;
    public static int OUTPUT_MODE_LEFT_FRONT = 1;
    public static int OUTPUT_MODE_RIGHT_FRONT = 2;

    public FilterConveyorBeltBlockEntity(BlockPos pos, BlockState state, BlockEntityType blockEntityType) {
        super(pos, state, blockEntityType);
        items = NonNullList.withSize(6, ItemStack.EMPTY);
        slotActuallyHasItem = new int[getContainerSize()];

        transferCooldownCounter = new int[4];
        transferSidewaysOffset = new int[4];
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        tag.putInt("LastRoundRobinOutDir", lastRoundRobinOutDir);
        tag.putInt("OutputMode", outputMode);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        lastRoundRobinOutDir = tag.getInt("LastRoundRobinOutDir");
        outputMode = tag.getInt("OutputMode");
    }

    public static int PROPERTY_DELEGATE_SIZE = 1;

    protected final ContainerData ContainerData = new ContainerData(){
        @Override
        public int get(int index) {
            if (index == 0) {
                return outputMode;
            }
            return 0;
        }

        @Override
        public void set(int index, int value) {
            if (index == 0) {
                if(level != null) {
                    outputMode = value;
                    level.setBlock(worldPosition, getBlockState().setValue(FilterConveyorBelt.OUTPUT_MODE, outputMode), 3);
                }
            }
        }

            @Override
            public int getCount() {
                return PROPERTY_DELEGATE_SIZE;
            }
    };

    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player player) {
        return new FilterConveyorBeltScreenHandler(syncId, inv, this, ContainerData);
    }

    @Override
    public boolean canMoveHereFromSide(Level world, int sideIndex){
        return false;
    }

    public static void clientTick(Level world, BlockPos pos, BlockState state, ConveyorBeltBlockEntity blockEntity) {
        if(!state.getValue(ConveyorBelt.ENABLED)){
            return;
        }

        for(int i = 0; i < 4; i++) {
            blockEntity.updateCooldowns(i);
        }
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, FilterConveyorBeltBlockEntity blockEntity) {
        if(!state.getValue(ConveyorBelt.ENABLED)){
            blockEntity.updateSlotActuallyEmptyHack();
            return;
        }

        for(int i = 0; i < 4; i++) {
            if (blockEntity.getItem(i).isEmpty()) {
                blockEntity.resetCooldowns(i);
                continue;
            }

            blockEntity.updateCooldowns(i);

            if (blockEntity.transferCooldownCounter[i] <= 0) {
                blockEntity.transferCooldownCounter[i] = 0;
                boolean moved = false;

                if (i == 2 || i == 3) {
                    Direction direction = state.getValue(ConveyorBelt.FACING);
                    if (i == 2 && blockEntity.outputMode != OUTPUT_MODE_LEFT_FRONT) {
                        direction = direction.getCounterClockWise();
                    }
                    if (i == 3 && blockEntity.outputMode != OUTPUT_MODE_RIGHT_FRONT) {
                        direction = direction.getClockWise();
                    }

                    blockEntity.moveToNextBelt(direction, i);
                } else {
                    int toSlot;

                    if(i == 0){
                        toSlot = i + 1;
                    }
                    else{
                        toSlot = blockEntity.getToSlotForFilter();
                    }

                    if (toSlot > -1) {
                        if (transferToEmpty(blockEntity, i, blockEntity, toSlot)) {
                            blockEntity.transferCooldownCounter[toSlot] = blockEntity.transferCooldown;
                            blockEntity.transferSidewaysOffset[toSlot] = blockEntity.transferSidewaysOffset[i];

                            if (toSlot > 1) {
                                blockEntity.lastRoundRobinOutDir = toSlot;
                            }

                            blockEntity.setChanged();
                        }
                    } else if (toSlot == -1) {
                        if (world.getGameTime() % 20 == 0) {
                            world.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.BLOCKS, 1.0F, 1.0F, true);
                        }
                    }
                }
            }
        }

        blockEntity.updateSlotActuallyEmptyHack();
    }

    public boolean slotStacksMatch(int inputSlot, int filterSlot){
        return ItemFilters.Filter(getItem(filterSlot), getItem(inputSlot));
    }

    public int getToSlotForFilter(){
        if(
                getItem(4).isEmpty() && getItem(5).isEmpty() ||
                (
                        slotStacksMatch(1, 4) &&
                        slotStacksMatch(1, 5)
                )
        ) {
            if (getItem(2).isEmpty() && getItem(3).isEmpty()) {
                if (lastRoundRobinOutDir != 2) {
                    return 2;
                }
                return 3;
            }

            if (getItem(2).isEmpty()) {
                return 2;
            }

            if (getItem(3).isEmpty()) {
                return 3;
            }

            return -2;
        }

        if(slotStacksMatch(1, 4)){
            return 2;
        }

        if(slotStacksMatch(1, 5)){
            return 3;
        }

        if(getItem(4).isEmpty()){
            return 2;
        }

        if(getItem(5).isEmpty()){
            return 3;
        }

        return -1;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        if(!getBlockState().getValue(ConveyorBelt.ENABLED)){
            return false;
        }

        Direction facing = getBlockState().getValue(ConveyorBelt.FACING);

        if(facing.getOpposite() == dir){
            return slot == 0 && canMoveToSlot(0);
        }

        if(dir == Direction.UP){
            return slot == 1 && canMoveHereFromSide(Objects.requireNonNull(getLevel()), 2);
        }

        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        if(slot == 4 || slot == 5){
            return false;
        }
        return true;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[] { 0, 1, 2, 3 };
    }
}
