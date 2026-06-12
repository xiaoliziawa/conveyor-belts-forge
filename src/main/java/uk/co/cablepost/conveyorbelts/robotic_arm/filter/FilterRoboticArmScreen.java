package uk.co.cablepost.conveyorbelts.robotic_arm.filter;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreen;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreenHandler;

public class FilterRoboticArmScreen extends RoboticArmScreen {
    public FilterRoboticArmScreen(RoboticArmScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
        TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/filter_robotic_arm.png");
    }
}
