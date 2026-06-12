package uk.co.cablepost.conveyorbelts;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import uk.co.cablepost.conveyorbelts.block.*;
import uk.co.cablepost.conveyorbelts.blockEntity.*;
import uk.co.cablepost.conveyorbelts.blockItem.ConveyorBeltBockItem;
import uk.co.cablepost.conveyorbelts.network.ConveyorBeltsNetworking;
import uk.co.cablepost.conveyorbelts.robotic_arm.base.RoboticArmScreenHandler;
import uk.co.cablepost.conveyorbelts.robotic_arm.filter.FilterRoboticArmScreenHandler;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldFilterRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.gold.GoldRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronFilterRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.iron.IronRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteFilterRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.netherite.NetheriteRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodFilterRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodFilterRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodRoboticArmBlock;
import uk.co.cablepost.conveyorbelts.robotic_arm.wood.WoodRoboticArmBlockEntity;
import uk.co.cablepost.conveyorbelts.screenHandler.ConveyorBeltScreenHandler;
import uk.co.cablepost.conveyorbelts.screenHandler.FilterConveyorBeltScreenHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod(ConveyorBelts.MOD_ID)
public class ConveyorBelts {
    public static final String MOD_ID = "conveyorbelts";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Map<UUID, Boolean> invertBeltPlacementOfPlayer = new HashMap<>();

    public static final int WOOD_TRANSFER_COOLDOWN = 30;
    public static final int IRON_TRANSFER_COOLDOWN = 4;
    public static final int GOLD_TRANSFER_COOLDOWN = 2;

    public static final double WOOD_ENTITY_MOVE_SPEED = 0.011f;
    public static final double IRON_ENTITY_MOVE_SPEED = 0.108f;
    public static final double GOLD_ENTITY_MOVE_SPEED = 0.375f;

    public static final int WOOD_MOVE_TO_CENTER_SPEED = 2;
    public static final int IRON_MOVE_TO_CENTER_SPEED = 5;
    public static final int GOLD_MOVE_TO_CENTER_SPEED = 12;

    public static final int WOOD_ROBOTIC_ARM_SPEED = 100;
    public static final int IRON_ROBOTIC_ARM_SPEED = 10;
    public static final int GOLD_ROBOTIC_ARM_SPEED = 6;
    public static final int NETHERITE_ROBOTIC_ARM_SPEED = 6;

    // Deferred Registers
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, MOD_ID);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MOD_ID);

    // DATA COMPONENTS
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> IS_FILTER_ITEM = DATA_COMPONENTS.registerComponentType(
            "is_filter_item",
            builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
    );

    private static BlockBehaviour.Properties woodBlockSettings() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).sound(SoundType.WOOD).strength(0.8f);
    }

    private static BlockBehaviour.Properties ironBlockSettings() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(0.8f);
    }

    private static BlockBehaviour.Properties goldBlockSettings() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).sound(SoundType.METAL).strength(0.8f);
    }

    private static BlockBehaviour.Properties netheriteBlockSettings() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).sound(SoundType.METAL).strength(0.8f);
    }

    // BLOCKS
    public static final DeferredBlock<WoodConveyorBelt> WOOD_CONVEYOR_BELT = BLOCKS.register("wood_conveyor_belt", () -> new WoodConveyorBelt(woodBlockSettings()));
    public static final DeferredBlock<IronConveyorBelt> IRON_CONVEYOR_BELT = BLOCKS.register("iron_conveyor_belt", () -> new IronConveyorBelt(ironBlockSettings()));
    public static final DeferredBlock<GoldConveyorBelt> GOLD_CONVEYOR_BELT = BLOCKS.register("gold_conveyor_belt", () -> new GoldConveyorBelt(goldBlockSettings()));

    public static final DeferredBlock<WoodSlopedConveyorBeltUp> WOOD_SLOPED_CONVEYOR_BELT_UP = BLOCKS.register("wood_sloped_conveyor_belt_up", () -> new WoodSlopedConveyorBeltUp(woodBlockSettings()));
    public static final DeferredBlock<IronSlopedConveyorBeltUp> IRON_SLOPED_CONVEYOR_BELT_UP = BLOCKS.register("iron_sloped_conveyor_belt_up", () -> new IronSlopedConveyorBeltUp(ironBlockSettings()));
    public static final DeferredBlock<GoldSlopedConveyorBeltUp> GOLD_SLOPED_CONVEYOR_BELT_UP = BLOCKS.register("gold_sloped_conveyor_belt_up", () -> new GoldSlopedConveyorBeltUp(goldBlockSettings()));

    public static final DeferredBlock<WoodSlopedConveyorBeltDown> WOOD_SLOPED_CONVEYOR_BELT_DOWN = BLOCKS.register("wood_sloped_conveyor_belt_down", () -> new WoodSlopedConveyorBeltDown(woodBlockSettings()));
    public static final DeferredBlock<IronSlopedConveyorBeltDown> IRON_SLOPED_CONVEYOR_BELT_DOWN = BLOCKS.register("iron_sloped_conveyor_belt_down", () -> new IronSlopedConveyorBeltDown(ironBlockSettings()));
    public static final DeferredBlock<GoldSlopedConveyorBeltDown> GOLD_SLOPED_CONVEYOR_BELT_DOWN = BLOCKS.register("gold_sloped_conveyor_belt_down", () -> new GoldSlopedConveyorBeltDown(goldBlockSettings()));

    public static final DeferredBlock<WoodFilterConveyorBelt> WOOD_FILTER_CONVEYOR_BELT = BLOCKS.register("wood_filter_conveyor_belt", () -> new WoodFilterConveyorBelt(woodBlockSettings()));
    public static final DeferredBlock<IronFilterConveyorBelt> IRON_FILTER_CONVEYOR_BELT = BLOCKS.register("iron_filter_conveyor_belt", () -> new IronFilterConveyorBelt(ironBlockSettings()));
    public static final DeferredBlock<GoldFilterConveyorBelt> GOLD_FILTER_CONVEYOR_BELT = BLOCKS.register("gold_filter_conveyor_belt", () -> new GoldFilterConveyorBelt(goldBlockSettings()));

    public static final DeferredBlock<WoodRoboticArmBlock> WOOD_ROBOTIC_ARM = BLOCKS.register("wood_robotic_arm", () -> new WoodRoboticArmBlock(woodBlockSettings().strength(1.4f)));
    public static final DeferredBlock<IronRoboticArmBlock> IRON_ROBOTIC_ARM = BLOCKS.register("iron_robotic_arm", () -> new IronRoboticArmBlock(ironBlockSettings().strength(1.4f)));
    public static final DeferredBlock<GoldRoboticArmBlock> GOLD_ROBOTIC_ARM = BLOCKS.register("gold_robotic_arm", () -> new GoldRoboticArmBlock(goldBlockSettings().strength(1.4f)));
    public static final DeferredBlock<NetheriteRoboticArmBlock> NETHERITE_ROBOTIC_ARM = BLOCKS.register("netherite_robotic_arm", () -> new NetheriteRoboticArmBlock(netheriteBlockSettings().strength(1.4f)));

    public static final DeferredBlock<WoodFilterRoboticArmBlock> WOOD_FILTER_ROBOTIC_ARM = BLOCKS.register("wood_filter_robotic_arm", () -> new WoodFilterRoboticArmBlock(woodBlockSettings().strength(1.4f)));
    public static final DeferredBlock<IronFilterRoboticArmBlock> IRON_FILTER_ROBOTIC_ARM = BLOCKS.register("iron_filter_robotic_arm", () -> new IronFilterRoboticArmBlock(ironBlockSettings().strength(1.4f)));
    public static final DeferredBlock<GoldFilterRoboticArmBlock> GOLD_FILTER_ROBOTIC_ARM = BLOCKS.register("gold_filter_robotic_arm", () -> new GoldFilterRoboticArmBlock(goldBlockSettings().strength(1.4f)));
    public static final DeferredBlock<NetheriteFilterRoboticArmBlock> NETHERITE_FILTER_ROBOTIC_ARM = BLOCKS.register("netherite_filter_robotic_arm", () -> new NetheriteFilterRoboticArmBlock(netheriteBlockSettings().strength(1.4f)));

    // ITEMS
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_CONVEYOR_BELT_ITEM = ITEMS.register("wood_conveyor_belt", () -> new ConveyorBeltBockItem(WOOD_CONVEYOR_BELT.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_CONVEYOR_BELT_ITEM = ITEMS.register("iron_conveyor_belt", () -> new ConveyorBeltBockItem(IRON_CONVEYOR_BELT.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_CONVEYOR_BELT_ITEM = ITEMS.register("gold_conveyor_belt", () -> new ConveyorBeltBockItem(GOLD_CONVEYOR_BELT.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_SLOPED_CONVEYOR_BELT_UP_ITEM = ITEMS.register("wood_sloped_conveyor_belt_up", () -> new ConveyorBeltBockItem(WOOD_SLOPED_CONVEYOR_BELT_UP.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_SLOPED_CONVEYOR_BELT_UP_ITEM = ITEMS.register("iron_sloped_conveyor_belt_up", () -> new ConveyorBeltBockItem(IRON_SLOPED_CONVEYOR_BELT_UP.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_SLOPED_CONVEYOR_BELT_UP_ITEM = ITEMS.register("gold_sloped_conveyor_belt_up", () -> new ConveyorBeltBockItem(GOLD_SLOPED_CONVEYOR_BELT_UP.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_SLOPED_CONVEYOR_BELT_DOWN_ITEM = ITEMS.register("wood_sloped_conveyor_belt_down", () -> new ConveyorBeltBockItem(WOOD_SLOPED_CONVEYOR_BELT_DOWN.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_SLOPED_CONVEYOR_BELT_DOWN_ITEM = ITEMS.register("iron_sloped_conveyor_belt_down", () -> new ConveyorBeltBockItem(IRON_SLOPED_CONVEYOR_BELT_DOWN.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_SLOPED_CONVEYOR_BELT_DOWN_ITEM = ITEMS.register("gold_sloped_conveyor_belt_down", () -> new ConveyorBeltBockItem(GOLD_SLOPED_CONVEYOR_BELT_DOWN.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_FILTER_CONVEYOR_BELT_ITEM = ITEMS.register("wood_filter_conveyor_belt", () -> new ConveyorBeltBockItem(WOOD_FILTER_CONVEYOR_BELT.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_FILTER_CONVEYOR_BELT_ITEM = ITEMS.register("iron_filter_conveyor_belt", () -> new ConveyorBeltBockItem(IRON_FILTER_CONVEYOR_BELT.get(), new Item.Properties()));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_FILTER_CONVEYOR_BELT_ITEM = ITEMS.register("gold_filter_conveyor_belt", () -> new ConveyorBeltBockItem(GOLD_FILTER_CONVEYOR_BELT.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> WOOD_ROBOTIC_ARM_ITEM = ITEMS.register("wood_robotic_arm", () -> new BlockItem(WOOD_ROBOTIC_ARM.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> IRON_ROBOTIC_ARM_ITEM = ITEMS.register("iron_robotic_arm", () -> new BlockItem(IRON_ROBOTIC_ARM.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> GOLD_ROBOTIC_ARM_ITEM = ITEMS.register("gold_robotic_arm", () -> new BlockItem(GOLD_ROBOTIC_ARM.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> NETHERITE_ROBOTIC_ARM_ITEM = ITEMS.register("netherite_robotic_arm", () -> new BlockItem(NETHERITE_ROBOTIC_ARM.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> WOOD_FILTER_ROBOTIC_ARM_ITEM = ITEMS.register("wood_filter_robotic_arm", () -> new BlockItem(WOOD_FILTER_ROBOTIC_ARM.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> IRON_FILTER_ROBOTIC_ARM_ITEM = ITEMS.register("iron_filter_robotic_arm", () -> new BlockItem(IRON_FILTER_ROBOTIC_ARM.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> GOLD_FILTER_ROBOTIC_ARM_ITEM = ITEMS.register("gold_filter_robotic_arm", () -> new BlockItem(GOLD_FILTER_ROBOTIC_ARM.get(), new Item.Properties()));
    public static final DeferredItem<BlockItem> NETHERITE_FILTER_ROBOTIC_ARM_ITEM = ITEMS.register("netherite_filter_robotic_arm", () -> new BlockItem(NETHERITE_FILTER_ROBOTIC_ARM.get(), new Item.Properties()));

    // BLOCK ENTITIES
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodConveyorBeltBlockEntity>> WOOD_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_conveyor_belt", () -> BlockEntityType.Builder.of(WoodConveyorBeltBlockEntity::new, WOOD_CONVEYOR_BELT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronConveyorBeltBlockEntity>> IRON_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_conveyor_belt", () -> BlockEntityType.Builder.of(IronConveyorBeltBlockEntity::new, IRON_CONVEYOR_BELT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldConveyorBeltBlockEntity>> GOLD_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_conveyor_belt", () -> BlockEntityType.Builder.of(GoldConveyorBeltBlockEntity::new, GOLD_CONVEYOR_BELT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodSlopedConveyorBeltUpBlockEntity>> WOOD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_sloped_conveyor_belt_up", () -> BlockEntityType.Builder.of(WoodSlopedConveyorBeltUpBlockEntity::new, WOOD_SLOPED_CONVEYOR_BELT_UP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronSlopedConveyorBeltUpBlockEntity>> IRON_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_sloped_conveyor_belt_up", () -> BlockEntityType.Builder.of(IronSlopedConveyorBeltUpBlockEntity::new, IRON_SLOPED_CONVEYOR_BELT_UP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldSlopedConveyorBeltUpBlockEntity>> GOLD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_sloped_conveyor_belt_up", () -> BlockEntityType.Builder.of(GoldSlopedConveyorBeltUpBlockEntity::new, GOLD_SLOPED_CONVEYOR_BELT_UP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodSlopedConveyorBeltDownBlockEntity>> WOOD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_sloped_conveyor_belt_down", () -> BlockEntityType.Builder.of(WoodSlopedConveyorBeltDownBlockEntity::new, WOOD_SLOPED_CONVEYOR_BELT_DOWN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronSlopedConveyorBeltDownBlockEntity>> IRON_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_sloped_conveyor_belt_down", () -> BlockEntityType.Builder.of(IronSlopedConveyorBeltDownBlockEntity::new, IRON_SLOPED_CONVEYOR_BELT_DOWN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldSlopedConveyorBeltDownBlockEntity>> GOLD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_sloped_conveyor_belt_down", () -> BlockEntityType.Builder.of(GoldSlopedConveyorBeltDownBlockEntity::new, GOLD_SLOPED_CONVEYOR_BELT_DOWN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodFilterConveyorBeltBlockEntity>> WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_filter_conveyor_belt", () -> BlockEntityType.Builder.of(WoodFilterConveyorBeltBlockEntity::new, WOOD_FILTER_CONVEYOR_BELT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronFilterConveyorBeltBlockEntity>> IRON_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_filter_conveyor_belt", () -> BlockEntityType.Builder.of(IronFilterConveyorBeltBlockEntity::new, IRON_FILTER_CONVEYOR_BELT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldFilterConveyorBeltBlockEntity>> GOLD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_filter_conveyor_belt", () -> BlockEntityType.Builder.of(GoldFilterConveyorBeltBlockEntity::new, GOLD_FILTER_CONVEYOR_BELT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodRoboticArmBlockEntity>> WOOD_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_robotic_arm", () -> BlockEntityType.Builder.of(WoodRoboticArmBlockEntity::new, WOOD_ROBOTIC_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronRoboticArmBlockEntity>> IRON_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_robotic_arm", () -> BlockEntityType.Builder.of(IronRoboticArmBlockEntity::new, IRON_ROBOTIC_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldRoboticArmBlockEntity>> GOLD_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_robotic_arm", () -> BlockEntityType.Builder.of(GoldRoboticArmBlockEntity::new, GOLD_ROBOTIC_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetheriteRoboticArmBlockEntity>> NETHERITE_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("netherite_robotic_arm", () -> BlockEntityType.Builder.of(NetheriteRoboticArmBlockEntity::new, NETHERITE_ROBOTIC_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodFilterRoboticArmBlockEntity>> WOOD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_filter_robotic_arm", () -> BlockEntityType.Builder.of(WoodFilterRoboticArmBlockEntity::new, WOOD_FILTER_ROBOTIC_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronFilterRoboticArmBlockEntity>> IRON_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_filter_robotic_arm", () -> BlockEntityType.Builder.of(IronFilterRoboticArmBlockEntity::new, IRON_FILTER_ROBOTIC_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldFilterRoboticArmBlockEntity>> GOLD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_filter_robotic_arm", () -> BlockEntityType.Builder.of(GoldFilterRoboticArmBlockEntity::new, GOLD_FILTER_ROBOTIC_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetheriteFilterRoboticArmBlockEntity>> NETHERITE_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("netherite_filter_robotic_arm", () -> BlockEntityType.Builder.of(NetheriteFilterRoboticArmBlockEntity::new, NETHERITE_FILTER_ROBOTIC_ARM.get()).build(null));

    // MENU TYPES
    public static final DeferredHolder<MenuType<?>, MenuType<ConveyorBeltScreenHandler>> CONVEYOR_BELT_MENU = MENUS.register("conveyor_belt_screen", () -> new MenuType<>(ConveyorBeltScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<FilterConveyorBeltScreenHandler>> FILTER_CONVEYOR_BELT_MENU = MENUS.register("filter_conveyor_belt_screen", () -> new MenuType<>(FilterConveyorBeltScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<RoboticArmScreenHandler>> ROBOTIC_ARM_MENU = MENUS.register("robotic_arm_screen", () -> new MenuType<>(RoboticArmScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<FilterRoboticArmScreenHandler>> FILTER_ROBOTIC_ARM_MENU = MENUS.register("filter_robotic_arm_screen", () -> new MenuType<>(FilterRoboticArmScreenHandler::new, FeatureFlags.VANILLA_SET));

    // CREATIVE TAB
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ITEM_GROUP = CREATIVE_TABS.register("main_creative_inventory_tab", () ->
            CreativeModeTab.builder()
                    .icon(() -> new ItemStack(IRON_CONVEYOR_BELT.get()))
                    .title(net.minecraft.network.chat.Component.translatable("itemGroup.conveyorbelts.items"))
                    .displayItems((params, output) -> {
                        output.accept(WOOD_CONVEYOR_BELT.get());
                        output.accept(WOOD_SLOPED_CONVEYOR_BELT_UP.get());
                        output.accept(WOOD_SLOPED_CONVEYOR_BELT_DOWN.get());
                        output.accept(WOOD_FILTER_CONVEYOR_BELT.get());
                        output.accept(IRON_CONVEYOR_BELT.get());
                        output.accept(IRON_SLOPED_CONVEYOR_BELT_UP.get());
                        output.accept(IRON_SLOPED_CONVEYOR_BELT_DOWN.get());
                        output.accept(IRON_FILTER_CONVEYOR_BELT.get());
                        output.accept(GOLD_CONVEYOR_BELT.get());
                        output.accept(GOLD_SLOPED_CONVEYOR_BELT_UP.get());
                        output.accept(GOLD_SLOPED_CONVEYOR_BELT_DOWN.get());
                        output.accept(GOLD_FILTER_CONVEYOR_BELT.get());
                        output.accept(WOOD_ROBOTIC_ARM.get());
                        output.accept(WOOD_FILTER_ROBOTIC_ARM.get());
                        output.accept(IRON_ROBOTIC_ARM.get());
                        output.accept(IRON_FILTER_ROBOTIC_ARM.get());
                        output.accept(GOLD_ROBOTIC_ARM.get());
                        output.accept(GOLD_FILTER_ROBOTIC_ARM.get());
                        output.accept(NETHERITE_ROBOTIC_ARM.get());
                        output.accept(NETHERITE_FILTER_ROBOTIC_ARM.get());
                    })
                    .build()
    );

    public ConveyorBelts(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(ConveyorBeltsNetworking::register);
        modEventBus.addListener(uk.co.cablepost.conveyorbelts.datagen.ConveyorBeltsDataGenerator::gatherData);
    }
}
