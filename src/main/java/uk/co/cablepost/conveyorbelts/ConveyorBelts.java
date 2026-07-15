package uk.co.cablepost.conveyorbelts;

import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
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
import uk.co.cablepost.conveyorbelts.datagen.ConveyorBeltsDataGenerator;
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

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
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

    private static <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(
            BlockEntityType.BlockEntitySupplier<? extends T> factory,
            Block block
    ) {
        return new BlockEntityType<>(factory, block);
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
    public static final DeferredBlock<WoodConveyorBelt> WOOD_CONVEYOR_BELT = BLOCKS.registerBlock("wood_conveyor_belt", WoodConveyorBelt::new, ConveyorBelts::woodBlockSettings);
    public static final DeferredBlock<IronConveyorBelt> IRON_CONVEYOR_BELT = BLOCKS.registerBlock("iron_conveyor_belt", IronConveyorBelt::new, ConveyorBelts::ironBlockSettings);
    public static final DeferredBlock<GoldConveyorBelt> GOLD_CONVEYOR_BELT = BLOCKS.registerBlock("gold_conveyor_belt", GoldConveyorBelt::new, ConveyorBelts::goldBlockSettings);

    public static final DeferredBlock<WoodSlopedConveyorBeltUp> WOOD_SLOPED_CONVEYOR_BELT_UP = BLOCKS.registerBlock("wood_sloped_conveyor_belt_up", WoodSlopedConveyorBeltUp::new, ConveyorBelts::woodBlockSettings);
    public static final DeferredBlock<IronSlopedConveyorBeltUp> IRON_SLOPED_CONVEYOR_BELT_UP = BLOCKS.registerBlock("iron_sloped_conveyor_belt_up", IronSlopedConveyorBeltUp::new, ConveyorBelts::ironBlockSettings);
    public static final DeferredBlock<GoldSlopedConveyorBeltUp> GOLD_SLOPED_CONVEYOR_BELT_UP = BLOCKS.registerBlock("gold_sloped_conveyor_belt_up", GoldSlopedConveyorBeltUp::new, ConveyorBelts::goldBlockSettings);

    public static final DeferredBlock<WoodSlopedConveyorBeltDown> WOOD_SLOPED_CONVEYOR_BELT_DOWN = BLOCKS.registerBlock("wood_sloped_conveyor_belt_down", WoodSlopedConveyorBeltDown::new, ConveyorBelts::woodBlockSettings);
    public static final DeferredBlock<IronSlopedConveyorBeltDown> IRON_SLOPED_CONVEYOR_BELT_DOWN = BLOCKS.registerBlock("iron_sloped_conveyor_belt_down", IronSlopedConveyorBeltDown::new, ConveyorBelts::ironBlockSettings);
    public static final DeferredBlock<GoldSlopedConveyorBeltDown> GOLD_SLOPED_CONVEYOR_BELT_DOWN = BLOCKS.registerBlock("gold_sloped_conveyor_belt_down", GoldSlopedConveyorBeltDown::new, ConveyorBelts::goldBlockSettings);

    public static final DeferredBlock<WoodFilterConveyorBelt> WOOD_FILTER_CONVEYOR_BELT = BLOCKS.registerBlock("wood_filter_conveyor_belt", WoodFilterConveyorBelt::new, ConveyorBelts::woodBlockSettings);
    public static final DeferredBlock<IronFilterConveyorBelt> IRON_FILTER_CONVEYOR_BELT = BLOCKS.registerBlock("iron_filter_conveyor_belt", IronFilterConveyorBelt::new, ConveyorBelts::ironBlockSettings);
    public static final DeferredBlock<GoldFilterConveyorBelt> GOLD_FILTER_CONVEYOR_BELT = BLOCKS.registerBlock("gold_filter_conveyor_belt", GoldFilterConveyorBelt::new, ConveyorBelts::goldBlockSettings);

    public static final DeferredBlock<WoodRoboticArmBlock> WOOD_ROBOTIC_ARM = BLOCKS.registerBlock("wood_robotic_arm", WoodRoboticArmBlock::new, () -> woodBlockSettings().strength(1.4f));
    public static final DeferredBlock<IronRoboticArmBlock> IRON_ROBOTIC_ARM = BLOCKS.registerBlock("iron_robotic_arm", IronRoboticArmBlock::new, () -> ironBlockSettings().strength(1.4f));
    public static final DeferredBlock<GoldRoboticArmBlock> GOLD_ROBOTIC_ARM = BLOCKS.registerBlock("gold_robotic_arm", GoldRoboticArmBlock::new, () -> goldBlockSettings().strength(1.4f));
    public static final DeferredBlock<NetheriteRoboticArmBlock> NETHERITE_ROBOTIC_ARM = BLOCKS.registerBlock("netherite_robotic_arm", NetheriteRoboticArmBlock::new, () -> netheriteBlockSettings().strength(1.4f));

    public static final DeferredBlock<WoodFilterRoboticArmBlock> WOOD_FILTER_ROBOTIC_ARM = BLOCKS.registerBlock("wood_filter_robotic_arm", WoodFilterRoboticArmBlock::new, () -> woodBlockSettings().strength(1.4f));
    public static final DeferredBlock<IronFilterRoboticArmBlock> IRON_FILTER_ROBOTIC_ARM = BLOCKS.registerBlock("iron_filter_robotic_arm", IronFilterRoboticArmBlock::new, () -> ironBlockSettings().strength(1.4f));
    public static final DeferredBlock<GoldFilterRoboticArmBlock> GOLD_FILTER_ROBOTIC_ARM = BLOCKS.registerBlock("gold_filter_robotic_arm", GoldFilterRoboticArmBlock::new, () -> goldBlockSettings().strength(1.4f));
    public static final DeferredBlock<NetheriteFilterRoboticArmBlock> NETHERITE_FILTER_ROBOTIC_ARM = BLOCKS.registerBlock("netherite_filter_robotic_arm", NetheriteFilterRoboticArmBlock::new, () -> netheriteBlockSettings().strength(1.4f));

    // ITEMS
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_CONVEYOR_BELT_ITEM = ITEMS.registerItem("wood_conveyor_belt", properties -> new ConveyorBeltBockItem(WOOD_CONVEYOR_BELT.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_CONVEYOR_BELT_ITEM = ITEMS.registerItem("iron_conveyor_belt", properties -> new ConveyorBeltBockItem(IRON_CONVEYOR_BELT.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_CONVEYOR_BELT_ITEM = ITEMS.registerItem("gold_conveyor_belt", properties -> new ConveyorBeltBockItem(GOLD_CONVEYOR_BELT.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_SLOPED_CONVEYOR_BELT_UP_ITEM = ITEMS.registerItem("wood_sloped_conveyor_belt_up", properties -> new ConveyorBeltBockItem(WOOD_SLOPED_CONVEYOR_BELT_UP.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_SLOPED_CONVEYOR_BELT_UP_ITEM = ITEMS.registerItem("iron_sloped_conveyor_belt_up", properties -> new ConveyorBeltBockItem(IRON_SLOPED_CONVEYOR_BELT_UP.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_SLOPED_CONVEYOR_BELT_UP_ITEM = ITEMS.registerItem("gold_sloped_conveyor_belt_up", properties -> new ConveyorBeltBockItem(GOLD_SLOPED_CONVEYOR_BELT_UP.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_SLOPED_CONVEYOR_BELT_DOWN_ITEM = ITEMS.registerItem("wood_sloped_conveyor_belt_down", properties -> new ConveyorBeltBockItem(WOOD_SLOPED_CONVEYOR_BELT_DOWN.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_SLOPED_CONVEYOR_BELT_DOWN_ITEM = ITEMS.registerItem("iron_sloped_conveyor_belt_down", properties -> new ConveyorBeltBockItem(IRON_SLOPED_CONVEYOR_BELT_DOWN.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_SLOPED_CONVEYOR_BELT_DOWN_ITEM = ITEMS.registerItem("gold_sloped_conveyor_belt_down", properties -> new ConveyorBeltBockItem(GOLD_SLOPED_CONVEYOR_BELT_DOWN.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> WOOD_FILTER_CONVEYOR_BELT_ITEM = ITEMS.registerItem("wood_filter_conveyor_belt", properties -> new ConveyorBeltBockItem(WOOD_FILTER_CONVEYOR_BELT.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> IRON_FILTER_CONVEYOR_BELT_ITEM = ITEMS.registerItem("iron_filter_conveyor_belt", properties -> new ConveyorBeltBockItem(IRON_FILTER_CONVEYOR_BELT.get(), properties));
    public static final DeferredItem<ConveyorBeltBockItem> GOLD_FILTER_CONVEYOR_BELT_ITEM = ITEMS.registerItem("gold_filter_conveyor_belt", properties -> new ConveyorBeltBockItem(GOLD_FILTER_CONVEYOR_BELT.get(), properties));
    public static final DeferredItem<BlockItem> WOOD_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("wood_robotic_arm", WOOD_ROBOTIC_ARM);
    public static final DeferredItem<BlockItem> IRON_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("iron_robotic_arm", IRON_ROBOTIC_ARM);
    public static final DeferredItem<BlockItem> GOLD_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("gold_robotic_arm", GOLD_ROBOTIC_ARM);
    public static final DeferredItem<BlockItem> NETHERITE_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("netherite_robotic_arm", NETHERITE_ROBOTIC_ARM);
    public static final DeferredItem<BlockItem> WOOD_FILTER_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("wood_filter_robotic_arm", WOOD_FILTER_ROBOTIC_ARM);
    public static final DeferredItem<BlockItem> IRON_FILTER_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("iron_filter_robotic_arm", IRON_FILTER_ROBOTIC_ARM);
    public static final DeferredItem<BlockItem> GOLD_FILTER_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("gold_filter_robotic_arm", GOLD_FILTER_ROBOTIC_ARM);
    public static final DeferredItem<BlockItem> NETHERITE_FILTER_ROBOTIC_ARM_ITEM = ITEMS.registerSimpleBlockItem("netherite_filter_robotic_arm", NETHERITE_FILTER_ROBOTIC_ARM);

    // BLOCK ENTITIES
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodConveyorBeltBlockEntity>> WOOD_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_conveyor_belt", () -> createBlockEntityType(WoodConveyorBeltBlockEntity::new, WOOD_CONVEYOR_BELT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronConveyorBeltBlockEntity>> IRON_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_conveyor_belt", () -> createBlockEntityType(IronConveyorBeltBlockEntity::new, IRON_CONVEYOR_BELT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldConveyorBeltBlockEntity>> GOLD_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_conveyor_belt", () -> createBlockEntityType(GoldConveyorBeltBlockEntity::new, GOLD_CONVEYOR_BELT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodSlopedConveyorBeltUpBlockEntity>> WOOD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_sloped_conveyor_belt_up", () -> createBlockEntityType(WoodSlopedConveyorBeltUpBlockEntity::new, WOOD_SLOPED_CONVEYOR_BELT_UP.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronSlopedConveyorBeltUpBlockEntity>> IRON_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_sloped_conveyor_belt_up", () -> createBlockEntityType(IronSlopedConveyorBeltUpBlockEntity::new, IRON_SLOPED_CONVEYOR_BELT_UP.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldSlopedConveyorBeltUpBlockEntity>> GOLD_SLOPED_CONVEYOR_BELT_UP_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_sloped_conveyor_belt_up", () -> createBlockEntityType(GoldSlopedConveyorBeltUpBlockEntity::new, GOLD_SLOPED_CONVEYOR_BELT_UP.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodSlopedConveyorBeltDownBlockEntity>> WOOD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_sloped_conveyor_belt_down", () -> createBlockEntityType(WoodSlopedConveyorBeltDownBlockEntity::new, WOOD_SLOPED_CONVEYOR_BELT_DOWN.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronSlopedConveyorBeltDownBlockEntity>> IRON_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_sloped_conveyor_belt_down", () -> createBlockEntityType(IronSlopedConveyorBeltDownBlockEntity::new, IRON_SLOPED_CONVEYOR_BELT_DOWN.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldSlopedConveyorBeltDownBlockEntity>> GOLD_SLOPED_CONVEYOR_BELT_DOWN_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_sloped_conveyor_belt_down", () -> createBlockEntityType(GoldSlopedConveyorBeltDownBlockEntity::new, GOLD_SLOPED_CONVEYOR_BELT_DOWN.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodFilterConveyorBeltBlockEntity>> WOOD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_filter_conveyor_belt", () -> createBlockEntityType(WoodFilterConveyorBeltBlockEntity::new, WOOD_FILTER_CONVEYOR_BELT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronFilterConveyorBeltBlockEntity>> IRON_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_filter_conveyor_belt", () -> createBlockEntityType(IronFilterConveyorBeltBlockEntity::new, IRON_FILTER_CONVEYOR_BELT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldFilterConveyorBeltBlockEntity>> GOLD_FILTER_CONVEYOR_BELT_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_filter_conveyor_belt", () -> createBlockEntityType(GoldFilterConveyorBeltBlockEntity::new, GOLD_FILTER_CONVEYOR_BELT.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodRoboticArmBlockEntity>> WOOD_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_robotic_arm", () -> createBlockEntityType(WoodRoboticArmBlockEntity::new, WOOD_ROBOTIC_ARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronRoboticArmBlockEntity>> IRON_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_robotic_arm", () -> createBlockEntityType(IronRoboticArmBlockEntity::new, IRON_ROBOTIC_ARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldRoboticArmBlockEntity>> GOLD_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_robotic_arm", () -> createBlockEntityType(GoldRoboticArmBlockEntity::new, GOLD_ROBOTIC_ARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetheriteRoboticArmBlockEntity>> NETHERITE_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("netherite_robotic_arm", () -> createBlockEntityType(NetheriteRoboticArmBlockEntity::new, NETHERITE_ROBOTIC_ARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodFilterRoboticArmBlockEntity>> WOOD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("wood_filter_robotic_arm", () -> createBlockEntityType(WoodFilterRoboticArmBlockEntity::new, WOOD_FILTER_ROBOTIC_ARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IronFilterRoboticArmBlockEntity>> IRON_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_filter_robotic_arm", () -> createBlockEntityType(IronFilterRoboticArmBlockEntity::new, IRON_FILTER_ROBOTIC_ARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GoldFilterRoboticArmBlockEntity>> GOLD_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("gold_filter_robotic_arm", () -> createBlockEntityType(GoldFilterRoboticArmBlockEntity::new, GOLD_FILTER_ROBOTIC_ARM.get()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetheriteFilterRoboticArmBlockEntity>> NETHERITE_FILTER_ROBOTIC_ARM_BLOCK_ENTITY = BLOCK_ENTITIES.register("netherite_filter_robotic_arm", () -> createBlockEntityType(NetheriteFilterRoboticArmBlockEntity::new, NETHERITE_FILTER_ROBOTIC_ARM.get()));

    // MENU TYPES
    public static final DeferredHolder<MenuType<?>, MenuType<ConveyorBeltScreenHandler>> CONVEYOR_BELT_MENU = MENUS.register("conveyor_belt_screen", () -> new MenuType<>(ConveyorBeltScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<FilterConveyorBeltScreenHandler>> FILTER_CONVEYOR_BELT_MENU = MENUS.register("filter_conveyor_belt_screen", () -> new MenuType<>(FilterConveyorBeltScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<RoboticArmScreenHandler>> ROBOTIC_ARM_MENU = MENUS.register("robotic_arm_screen", () -> new MenuType<>(RoboticArmScreenHandler::new, FeatureFlags.VANILLA_SET));
    public static final DeferredHolder<MenuType<?>, MenuType<FilterRoboticArmScreenHandler>> FILTER_ROBOTIC_ARM_MENU = MENUS.register("filter_robotic_arm_screen", () -> new MenuType<>(FilterRoboticArmScreenHandler::new, FeatureFlags.VANILLA_SET));

    // CREATIVE TAB
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ITEM_GROUP = CREATIVE_TABS.register("main_creative_inventory_tab", () ->
            CreativeModeTab.builder()
                    .icon(() -> new ItemStack(IRON_CONVEYOR_BELT.get()))
                    .title(Component.translatable("itemGroup.conveyorbelts.items"))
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
        modEventBus.addListener(ConveyorBeltsDataGenerator::gatherData);
    }
}
