package uk.co.cablepost.conveyorbelts.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntity.FilterConveyorBeltBlockEntity;
import uk.co.cablepost.conveyorbelts.network.ConveyorBeltsNetworking;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

public class FilterConveyorBeltScreen extends AbstractContainerScreen<FilterConveyorBeltScreenHandler> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/filter_conveyor_belt.png");
    private static final ResourceLocation SETTINGS_TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/filter_conveyor_belt_settings.png");

    public boolean settingsScreen = false;
    public int outputDirectionsMode = 0;

    public FilterConveyorBeltScreen(FilterConveyorBeltScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(settingsScreen ? SETTINGS_TEXTURE : TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        outputDirectionsMode = menu.getOutputDirectionsMode();

        if(settingsScreen){
            context.drawString(this.font, Component.literal("Output A"), x + 29, y + 28, 4210752, false);
            context.drawString(this.font, Component.literal("Left"), x + 38, y + 39, 4210752, false);
            context.drawString(this.font, Component.literal("Back"), x + 38, y + 51, 4210752, false);

            if(outputDirectionsMode == FilterConveyorBeltBlockEntity.OUTPUT_MODE_LEFT_FRONT){
                context.drawString(this.font, Component.literal("x"), x + 30, y + 51, 0xffffff, false);
            }
            else {
                context.drawString(this.font, Component.literal("x"), x + 30, y + 39, 0xffffff, false);
            }

            context.drawString(this.font, Component.literal("Output B"), x + 106, y + 28, 4210752, false);
            context.drawString(this.font, Component.literal("Right"), x + 115, y + 39, 4210752, false);
            context.drawString(this.font, Component.literal("Back"), x + 115, y + 51, 4210752, false);

            if(outputDirectionsMode == FilterConveyorBeltBlockEntity.OUTPUT_MODE_RIGHT_FRONT){
                context.drawString(this.font, Component.literal("x"), x + 107, y + 51, 0xffffff, false);
            }
            else {
                context.drawString(this.font, Component.literal("x"), x + 107, y + 39, 0xffffff, false);
            }
        }
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        if(settingsScreen) {
            this.renderBackground(context, mouseX, mouseY, delta);
            this.renderBg(context, delta, mouseX, mouseY);
            this.hoveredSlot = null;
            context.drawString(this.font, this.title, this.leftPos + this.titleLabelX, this.topPos + this.titleLabelY, 4210752, false);
        }
        else{
            super.render(context, mouseX, mouseY, delta);
            this.renderTooltip(context, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (minecraft == null || minecraft.player == null || minecraft.player.isSpectator()) {
            return super.mouseClicked(mouseX, mouseY, button);
        }

        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        double mx = mouseX - x;
        double my = mouseY - y;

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
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }

    private void sendOutputDirectionsMode(){
        ConveyorBeltsNetworking.sendFilterConveyorBeltOutputDirectionsMode(outputDirectionsMode);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - this.font.width(title)) / 2;
    }
}
