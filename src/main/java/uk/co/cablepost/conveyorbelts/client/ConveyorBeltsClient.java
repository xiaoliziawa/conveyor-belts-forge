package uk.co.cablepost.conveyorbelts.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.blockEntityRenderer.ConveyorBeltBlockEntityRenderer;
import uk.co.cablepost.conveyorbelts.network.ConveyorBeltsNetworking;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmBlockEntityRenderer;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmModel;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreen;
import uk.co.cablepost.conveyorbelts.robotic_arm.filter.FilterRoboticArmScreen;
import uk.co.cablepost.conveyorbelts.screen.ConveyorBeltScreen;
import uk.co.cablepost.conveyorbelts.screen.FilterConveyorBeltScreen;

@Mod(value = ConveyorBelts.MOD_ID, dist = Dist.CLIENT)
public class ConveyorBeltsClient {

    public static KeyMapping beltPlacementKeyBinding;
    public static boolean invertBeltPlacement = false;
    public static final KeyMapping.Category KEY_CATEGORY = new KeyMapping.Category(ConveyorBelts.id("main"));

    public static final ModelLayerLocation ROBOTIC_ARM_MODEL_LAYER = new ModelLayerLocation(ConveyorBelts.id("robotic_arm_model_layer"), "main");

    public ConveyorBeltsClient(IEventBus modEventBus) {
        modEventBus.addListener(this::registerScreens);
        modEventBus.addListener(this::registerRenderers);
        modEventBus.addListener(this::registerLayerDefinitions);
        modEventBus.addListener(this::registerKeyMappings);
        modEventBus.addListener(this::registerClientPayloadHandlers);

        NeoForge.EVENT_BUS.register(this);
    }

    private void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ConveyorBelts.CONVEYOR_BELT_MENU.get(), ConveyorBeltScreen::new);
        event.register(ConveyorBelts.FILTER_CONVEYOR_BELT_MENU.get(), FilterConveyorBeltScreen::new);
        event.register(ConveyorBelts.ROBOTIC_ARM_MENU.get(), RoboticArmScreen::new);
        event.register(ConveyorBelts.FILTER_ROBOTIC_ARM_MENU.get(), FilterRoboticArmScreen::new);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        //==== REGULAR ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        //==== SLOPED UP ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        //==== SLOPED DOWN ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        //==== FILTER ====
        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY.get(), ConveyorBeltBlockEntityRenderer::new);

        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.NETHERITE_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);

        event.registerBlockEntityRenderer(ConveyorBelts.WOOD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.IRON_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.GOLD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ConveyorBelts.NETHERITE_FILTER_ROBOTIC_ARM_BLOCK_ENTITY.get(), RoboticArmBlockEntityRenderer::new);
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(ROBOTIC_ARM_MODEL_LAYER, RoboticArmModel::getTexturedModelData);
    }

    private void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(KEY_CATEGORY);
        beltPlacementKeyBinding = new KeyMapping(
                "key.conveyorbelts.belt_key",
                KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KEY_CATEGORY
        );
        event.register(beltPlacementKeyBinding);
    }

    private void registerClientPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(ConveyorBeltsNetworking.SyncBeltDataPayload.TYPE, ConveyorBeltsClientNetworking::handleSyncBeltData);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        if (beltPlacementKeyBinding == null) {
            return;
        }

        while (beltPlacementKeyBinding.consumeClick()) {
            onBeltKey();
        }
    }

    @SubscribeEvent
    public void onPlayerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        invertBeltPlacement = true;
        invertBeltPlacement(false);
    }

    public static void onBeltKey(){
        Minecraft client = Minecraft.getInstance();
        if(client.player == null){
            return;
        }

        if(client.player.isShiftKeyDown()){
            cycleBeltElevationType();
        }
        else {
            invertBeltPlacement(true);
        }
    }

    public static void invertBeltPlacement(boolean sendChatMessage){
        invertBeltPlacement = !invertBeltPlacement;

        ConveyorBeltsClientNetworking.sendInvertBeltPlacement(invertBeltPlacement, sendChatMessage);
    }

    public static void cycleBeltElevationType(){
        ConveyorBeltsClientNetworking.sendCycleBeltElevationType();
    }
}
