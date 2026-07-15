package uk.co.cablepost.conveyorbelts.network;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;
import uk.co.cablepost.conveyorbelts.block.ConveyorBelt;
import uk.co.cablepost.conveyorbelts.blockItem.ConveyorBeltBockItem;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreenHandler;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

public final class ConveyorBeltsNetworking {
    private static final String PROTOCOL_VERSION = "1";

    private ConveyorBeltsNetworking() {
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToServer(
                UpdateInvertBeltPlacementPayload.TYPE,
                UpdateInvertBeltPlacementPayload.STREAM_CODEC,
                ConveyorBeltsNetworking::handleUpdateInvertBeltPlacement
        );
        registrar.playToServer(
                CycleBeltElevationTypePayload.TYPE,
                CycleBeltElevationTypePayload.STREAM_CODEC,
                ConveyorBeltsNetworking::handleCycleBeltElevationType
        );
        registrar.playToServer(
                UpdateRoboticArmInsertModePayload.TYPE,
                UpdateRoboticArmInsertModePayload.STREAM_CODEC,
                ConveyorBeltsNetworking::handleUpdateRoboticArmInsertMode
        );
        registrar.playToServer(
                UpdateFilterConveyorBeltOutputDirectionsModePayload.TYPE,
                UpdateFilterConveyorBeltOutputDirectionsModePayload.STREAM_CODEC,
                ConveyorBeltsNetworking::handleUpdateFilterConveyorBeltOutputDirectionsMode
        );
        registrar.playToClient(
                SyncBeltDataPayload.TYPE,
                SyncBeltDataPayload.STREAM_CODEC
        );
    }

    public static void sendBeltDataSync(ServerLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) {
            PacketDistributor.sendToPlayersTrackingChunk(
                    level,
                    ChunkPos.containing(pos),
                    new SyncBeltDataPayload(pos, be.getUpdateTag(level.registryAccess()))
            );
        }
    }

    // ==== Handlers ====

    private static void handleUpdateInvertBeltPlacement(UpdateInvertBeltPlacementPayload payload, IPayloadContext context) {
        Player player = context.player();

        ConveyorBelts.invertBeltPlacementOfPlayer.put(player.getUUID(), payload.invert());
        if (payload.sendChatMessage()) {
            if (payload.invert()) {
                player.sendSystemMessage(Component.translatable("text.conveyorbelts.belt_will_place_away.message").withStyle(ChatFormatting.GRAY));
            } else {
                player.sendSystemMessage(Component.translatable("text.conveyorbelts.belt_will_place_towards.message").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private static void handleCycleBeltElevationType(CycleBeltElevationTypePayload payload, IPayloadContext context) {
        Player player = context.player();

        ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (stack.getItem() instanceof ConveyorBeltBockItem item && item.getBlock() instanceof ConveyorBelt belt) {
            Identifier next = belt.getNextCycleBeltType();
            if (next != null) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.getValue(next), stack.getCount()));
            }
        }
    }

    private static void handleUpdateRoboticArmInsertMode(UpdateRoboticArmInsertModePayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!player.isSpectator() && player.containerMenu instanceof RoboticArmScreenHandler menu) {
            menu.setSelectedInsertMode(payload.insertMode());
        }
    }

    private static void handleUpdateFilterConveyorBeltOutputDirectionsMode(UpdateFilterConveyorBeltOutputDirectionsModePayload payload, IPayloadContext context) {
        Player player = context.player();
        if (!player.isSpectator() && player.containerMenu instanceof FilterConveyorBeltScreenHandler menu) {
            menu.setOutputDirectionsMode(payload.outputDirectionsMode());
        }
    }

    public record UpdateInvertBeltPlacementPayload(boolean invert, boolean sendChatMessage) implements CustomPacketPayload {
        public static final Type<UpdateInvertBeltPlacementPayload> TYPE = new Type<>(ConveyorBelts.id("update_invert_belt_placement"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UpdateInvertBeltPlacementPayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, UpdateInvertBeltPlacementPayload::invert,
                ByteBufCodecs.BOOL, UpdateInvertBeltPlacementPayload::sendChatMessage,
                UpdateInvertBeltPlacementPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record CycleBeltElevationTypePayload() implements CustomPacketPayload {
        public static final Type<CycleBeltElevationTypePayload> TYPE = new Type<>(ConveyorBelts.id("cycle_belt_elevation_type"));
        public static final StreamCodec<RegistryFriendlyByteBuf, CycleBeltElevationTypePayload> STREAM_CODEC = StreamCodec.unit(new CycleBeltElevationTypePayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record UpdateRoboticArmInsertModePayload(int insertMode) implements CustomPacketPayload {
        public static final Type<UpdateRoboticArmInsertModePayload> TYPE = new Type<>(ConveyorBelts.id("update_robotic_arm_insert_mode"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UpdateRoboticArmInsertModePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, UpdateRoboticArmInsertModePayload::insertMode,
                UpdateRoboticArmInsertModePayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record UpdateFilterConveyorBeltOutputDirectionsModePayload(int outputDirectionsMode) implements CustomPacketPayload {
        public static final Type<UpdateFilterConveyorBeltOutputDirectionsModePayload> TYPE = new Type<>(ConveyorBelts.id("update_filter_conveyor_belt_output_directions_mode"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UpdateFilterConveyorBeltOutputDirectionsModePayload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, UpdateFilterConveyorBeltOutputDirectionsModePayload::outputDirectionsMode,
                UpdateFilterConveyorBeltOutputDirectionsModePayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record SyncBeltDataPayload(BlockPos pos, CompoundTag tag) implements CustomPacketPayload {
        public static final Type<SyncBeltDataPayload> TYPE = new Type<>(ConveyorBelts.id("sync_belt_data"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncBeltDataPayload> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, SyncBeltDataPayload::pos,
                ByteBufCodecs.COMPOUND_TAG, SyncBeltDataPayload::tag,
                SyncBeltDataPayload::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
