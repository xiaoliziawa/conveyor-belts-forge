package uk.co.cablepost.conveyorbelts.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.client.ConveyorBeltsClientNetworking;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

public class FilterConveyorBeltScreen extends AbstractContainerScreen<FilterConveyorBeltScreenHandler> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/filter_conveyor_belt.png");
    private static final Identifier SETTINGS_TEXTURE = Identifier.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/filter_conveyor_belt_settings.png");

    public boolean settingsScreen = false;
    public int outputDirectionsMode = 0;

    public FilterConveyorBeltScreen(FilterConveyorBeltScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(RenderPipelines.GUI_TEXTURED, settingsScreen ? SETTINGS_TEXTURE : TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        outputDirectionsMode = menu.getOutputDirectionsMode();

        if(settingsScreen){
            context.text(this.font, Component.translatable("screen.conveyorbelts.output_a"), x + 29, y + 28, 4210752, false);
            context.text(this.font, Component.translatable("screen.conveyorbelts.left"), x + 38, y + 39, 4210752, false);
            context.text(this.font, Component.translatable("screen.conveyorbelts.back"), x + 38, y + 51, 4210752, false);

            if(outputDirectionsMode == FilterConveyorBeltBlockEntity.OUTPUT_MODE_LEFT_FRONT){
                context.text(this.font, "x", x + 30, y + 51, 0xffffff, false);
            }
            else {
                context.text(this.font, "x", x + 30, y + 39, 0xffffff, false);
            }

            context.text(this.font, Component.translatable("screen.conveyorbelts.output_b"), x + 106, y + 28, 4210752, false);
            context.text(this.font, Component.translatable("screen.conveyorbelts.right"), x + 115, y + 39, 4210752, false);
            context.text(this.font, Component.translatable("screen.conveyorbelts.back"), x + 115, y + 51, 4210752, false);

            if(outputDirectionsMode == FilterConveyorBeltBlockEntity.OUTPUT_MODE_RIGHT_FRONT){
                context.text(this.font, "x", x + 107, y + 51, 0xffffff, false);
            }
            else {
                context.text(this.font, "x", x + 107, y + 39, 0xffffff, false);
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        if(settingsScreen) {
            this.hoveredSlot = null;
            context.text(this.font, this.title, this.leftPos + this.titleLabelX, this.topPos + this.titleLabelY, 4210752, false);
        }
        else{
            super.extractRenderState(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (minecraft == null || minecraft.player == null || minecraft.player.isSpectator()) {
            return super.mouseClicked(event, doubleClick);
        }

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        double mx = event.x() - x;
        double my = event.y() - y;

        if(mx >= 158 && mx <= 168 && my >= 7 && my <= 18){
            minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
            settingsScreen = !settingsScreen;
        }

        if(settingsScreen){
            if(mx >= 29 && mx <= 36){
                if(my >= 40 && my <= 47){
                    if(outputDirectionsMode == FilterConveyorBeltBlockEntity.OUTPUT_MODE_LEFT_FRONT){
                        outputDirectionsMode = FilterConveyorBeltBlockEntity.OUTPUT_MODE_NORMAL;

                        minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
                        sendOutputDirectionsMode();
                        return true;
                    }
                }
                if(my >= 52 && my <= 59){
                    if(outputDirectionsMode != FilterConveyorBeltBlockEntity.OUTPUT_MODE_LEFT_FRONT){
                        outputDirectionsMode = FilterConveyorBeltBlockEntity.OUTPUT_MODE_LEFT_FRONT;

                        minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
                        sendOutputDirectionsMode();
                        return true;
                    }
                }
            }

            if(mx >= 106 && mx <= 113){
                if(my >= 40 && my <= 47){
                    if(outputDirectionsMode == FilterConveyorBeltBlockEntity.OUTPUT_MODE_RIGHT_FRONT){
                        outputDirectionsMode = FilterConveyorBeltBlockEntity.OUTPUT_MODE_NORMAL;

                        minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
                        sendOutputDirectionsMode();
                        return true;
                    }
                }
                if(my >= 52 && my <= 59){
                    if(outputDirectionsMode != FilterConveyorBeltBlockEntity.OUTPUT_MODE_RIGHT_FRONT){
                        outputDirectionsMode = FilterConveyorBeltBlockEntity.OUTPUT_MODE_RIGHT_FRONT;

                        minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
                        sendOutputDirectionsMode();
                        return true;
                    }
                }
            }

            return false;
        }
        else{
            return super.mouseClicked(event, doubleClick);
        }
    }

    private void sendOutputDirectionsMode(){
        ConveyorBeltsClientNetworking.sendFilterConveyorBeltOutputDirectionsMode(outputDirectionsMode);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - this.font.width(title)) / 2;
    }
}
