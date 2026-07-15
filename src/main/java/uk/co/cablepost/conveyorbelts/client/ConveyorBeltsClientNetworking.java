package uk.co.cablepost.conveyorbelts.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import uk.co.cablepost.conveyorbelts.network.ConveyorBeltsNetworking;

public final class ConveyorBeltsClientNetworking {
    private ConveyorBeltsClientNetworking() {
    }

    public static void sendInvertBeltPlacement(boolean invert, boolean sendChatMessage) {
        ClientPacketDistributor.sendToServer(new ConveyorBeltsNetworking.UpdateInvertBeltPlacementPayload(invert, sendChatMessage));
    }

    public static void sendCycleBeltElevationType() {
        ClientPacketDistributor.sendToServer(new ConveyorBeltsNetworking.CycleBeltElevationTypePayload());
    }

    public static void sendRoboticArmInsertMode(int insertMode) {
        ClientPacketDistributor.sendToServer(new ConveyorBeltsNetworking.UpdateRoboticArmInsertModePayload(insertMode));
    }

    public static void sendFilterConveyorBeltOutputDirectionsMode(int outputDirectionsMode) {
        ClientPacketDistributor.sendToServer(new ConveyorBeltsNetworking.UpdateFilterConveyorBeltOutputDirectionsModePayload(outputDirectionsMode));
    }

    public static void handleSyncBeltData(ConveyorBeltsNetworking.SyncBeltDataPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) {
                return;
            }

            BlockEntity blockEntity = minecraft.level.getBlockEntity(payload.pos());
            if (blockEntity != null) {
                blockEntity.handleUpdateTag(
                        TagValueInput.create(ProblemReporter.DISCARDING, minecraft.level.registryAccess(), payload.tag())
                );
            }
        });
    }
}
