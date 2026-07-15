package uk.co.cablepost.conveyorbelts.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

public class RoboticArmRenderState extends BlockEntityRenderState {
    public final ItemStackRenderState heldItem = new ItemStackRenderState();
    public Direction facing = Direction.NORTH;
    public Identifier texture;
    public float movementProgress;
    public float reachMultiplier = 40.0F;
    public float shoulderYaw;
    public float firstArmPitch;
    public float elbowPitch;
    public boolean holdingItem;
}
