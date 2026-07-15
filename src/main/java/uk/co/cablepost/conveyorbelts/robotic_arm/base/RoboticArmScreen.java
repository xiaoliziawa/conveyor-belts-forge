package uk.co.cablepost.conveyorbelts.robotic_arm.base;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.client.ConveyorBeltsClientNetworking;

public class RoboticArmScreen extends AbstractContainerScreen<RoboticArmScreenHandler> {
    public Identifier TEXTURE = Identifier.fromNamespaceAndPath(ConveyorBelts.MOD_ID, "textures/gui/container/robotic_arm.png");

    public boolean insertSide;
    public boolean insertTop;

    public RoboticArmScreen(RoboticArmScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        context.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, imageWidth, imageHeight, 256, 256);

        context.text(this.font, Component.translatable("screen.conveyorbelts.insert"), x + 120, y + 27, 4210752, false);
        context.text(this.font, Component.translatable("screen.conveyorbelts.side"), x + 131, y + 39, 4210752, false);
        context.text(this.font, Component.translatable("screen.conveyorbelts.top"), x + 131, y + 51, 4210752, false);

        getInsertMode();

        if(insertSide){
            context.text(this.font, "x", x + 121, y + 39, 0xffffff, false);
        }

        if(insertTop){
            context.text(this.font, "x", x + 121, y + 51, 0xffffff, false);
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

        return super.mouseClicked(event, doubleClick);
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

        ConveyorBeltsClientNetworking.sendRoboticArmInsertMode(toSend);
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
