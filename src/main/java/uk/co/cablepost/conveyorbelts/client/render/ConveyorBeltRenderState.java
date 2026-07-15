package uk.co.cablepost.conveyorbelts.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;

public class ConveyorBeltRenderState extends BlockEntityRenderState {
    public static final int MAX_RENDERED_SLOTS = 4;

    public final ItemStackRenderState[] items = new ItemStackRenderState[MAX_RENDERED_SLOTS];
    public final int[] transferCooldownCounters = new int[MAX_RENDERED_SLOTS];
    public final int[] sidewaysOffsets = new int[MAX_RENDERED_SLOTS];
    public Direction facing = Direction.NORTH;
    public int transferCooldown = 1;
    public int outputMode;
    public int renderedSlots = 3;
    public boolean slopedUp;
    public boolean slopedDown;
    public boolean upperHalf;

    public ConveyorBeltRenderState() {
        for (int slot = 0; slot < items.length; slot++) {
            items[slot] = new ItemStackRenderState();
        }
    }
}
