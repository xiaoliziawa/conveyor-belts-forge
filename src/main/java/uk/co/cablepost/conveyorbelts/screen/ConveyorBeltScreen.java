package uk.co.cablepost.conveyorbelts.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;

public class ConveyorBeltScreen extends AbstractContainerScreen<ConveyorBeltScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/conveyor_belt.png");

    public ConveyorBeltScreen(ConveyorBeltScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - this.font.width(title)) / 2;
    }
}
