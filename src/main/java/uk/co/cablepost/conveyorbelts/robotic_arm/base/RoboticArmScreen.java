package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.network.ConveyorBeltsNetworking;

public class RoboticArmScreen extends AbstractContainerScreen<RoboticArmScreenHandler> {
    public ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/robotic_arm.png");

    public boolean insertSide;
    public boolean insertTop;

    public RoboticArmScreen(RoboticArmScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(TEXTURE, x, y, 0, 0, imageWidth, imageHeight);

        context.drawString(this.font, Component.literal("Insert:"), x + 120, y + 27, 4210752, false);
        context.drawString(this.font, Component.literal("Side"), x + 131, y + 39, 4210752, false);
        context.drawString(this.font, Component.literal("Top"), x + 131, y + 51, 4210752, false);

        getInsertMode();

        if(insertSide){
            context.drawString(this.font, Component.literal("x"), x + 121, y + 39, 0xffffff, false);
        }

        if(insertTop){
            context.drawString(this.font, Component.literal("x"), x + 121, y + 51, 0xffffff, false);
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

        if(mx >= 120 && mx <= 127){
            if(my >= 40 && my <= 47){
                insertSide = !insertSide;
                minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
                applyInsertMode();
            }

            if(my >= 52 && my <= 59){
                insertTop = !insertTop;
                minecraft.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.3f, 1.0f);
                applyInsertMode();
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.renderTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = (imageWidth - this.font.width(title)) / 2;
    }

    private void applyInsertMode(){
        int toSend = 0;
        if(insertSide && insertTop){
            toSend = RoboticArmBlockEntity.INSERT_MODE_SIDE_TOP;
        }
        else if(insertSide){
            toSend = RoboticArmBlockEntity.INSERT_MODE_SIDE;
        }
        else if(insertTop){
            toSend = RoboticArmBlockEntity.INSERT_MODE_TOP;
        }
        else{
            toSend = RoboticArmBlockEntity.INSERT_MODE_NONE;
        }

        ConveyorBeltsNetworking.sendRoboticArmInsertMode(toSend);
    }

    private void getInsertMode(){
        int insertMode = menu.getSelectedInsertMode();

        if(insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE_TOP){
            insertSide = true;
            insertTop = true;
        }
        else if(insertMode == RoboticArmBlockEntity.INSERT_MODE_SIDE){
            insertSide = true;
            insertTop = false;
        }
        else if(insertMode == RoboticArmBlockEntity.INSERT_MODE_TOP){
            insertSide = false;
            insertTop = true;
        }
        else{
            insertSide = false;
            insertTop = false;
        }
    }
}
