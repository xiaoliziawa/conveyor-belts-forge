package uk.co.cablepost.conveyorbelts.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import uk.co.cablepost.conveyorbelts.ConveyorBelts;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    @Override
    protected void buildRecipes() {
        RecipeOutput out = output;
        woodRecipes(out);

        metalRecipes(
                out, "iron",
                ConveyorBelts.IRON_CONVEYOR_BELT.get(),
                ConveyorBelts.IRON_SLOPED_CONVEYOR_BELT_UP.get(),
                ConveyorBelts.IRON_SLOPED_CONVEYOR_BELT_DOWN.get(),
                ConveyorBelts.IRON_FILTER_CONVEYOR_BELT.get(),
                ConveyorBelts.IRON_ROBOTIC_ARM.get(),
                ConveyorBelts.IRON_FILTER_ROBOTIC_ARM.get(),
                Items.IRON_NUGGET, Items.IRON_INGOT, 16, Items.HEAVY_WEIGHTED_PRESSURE_PLATE
        );

        metalRecipes(
                out, "gold",
                ConveyorBelts.GOLD_CONVEYOR_BELT.get(),
                ConveyorBelts.GOLD_SLOPED_CONVEYOR_BELT_UP.get(),
                ConveyorBelts.GOLD_SLOPED_CONVEYOR_BELT_DOWN.get(),
                ConveyorBelts.GOLD_FILTER_CONVEYOR_BELT.get(),
                ConveyorBelts.GOLD_ROBOTIC_ARM.get(),
                ConveyorBelts.GOLD_FILTER_ROBOTIC_ARM.get(),
                Items.GOLD_NUGGET, Items.GOLD_INGOT, 8, Items.LIGHT_WEIGHTED_PRESSURE_PLATE
        );

        netheriteRecipes(out);
    }

    private void woodRecipes(RecipeOutput out) {
        ItemLike belt = ConveyorBelts.WOOD_CONVEYOR_BELT.get();
        ItemLike up = ConveyorBelts.WOOD_SLOPED_CONVEYOR_BELT_UP.get();
        ItemLike down = ConveyorBelts.WOOD_SLOPED_CONVEYOR_BELT_DOWN.get();
        ItemLike filter = ConveyorBelts.WOOD_FILTER_CONVEYOR_BELT.get();
        ItemLike arm = ConveyorBelts.WOOD_ROBOTIC_ARM.get();
        ItemLike filterArm = ConveyorBelts.WOOD_FILTER_ROBOTIC_ARM.get();

        // Conveyor belt x16 (leather variant)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, belt, 16)
                .pattern("PLP")
                .pattern("W W")
                .define('P', ItemTags.PLANKS)
                .define('L', Items.LEATHER)
                .define('W', ItemTags.LOGS)
                .unlockedBy("has_planks", has(ItemTags.PLANKS))
                .save(out, recipeKey("wood_conveyor_belt_using_leather"));

        // Conveyor belt x16 (dried kelp variant)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, belt, 16)
                .pattern("PLP")
                .pattern("W W")
                .define('P', ItemTags.PLANKS)
                .define('L', Items.DRIED_KELP)
                .define('W', ItemTags.LOGS)
                .unlockedBy("has_planks", has(ItemTags.PLANKS))
                .save(out, recipeKey("wood_conveyor_belt_using_dried_kelp"));

        // Robotic arm x2
        ShapedRecipeBuilder.shaped(items, RecipeCategory.REDSTONE, arm, 2)
                .pattern("SCS")
                .pattern(" B ")
                .pattern("PPP")
                .define('S', ItemTags.PLANKS)
                .define('B', ItemTags.LOGS)
                .define('C', Items.COPPER_INGOT)
                .define('P', ItemTags.WOODEN_PRESSURE_PLATES)
                .unlockedBy("has_copper", has(Items.COPPER_INGOT))
                .save(out, recipeKey("wood_robotic_arm"));

        // Filter conveyor belt x2 (corners are planks tag)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, filter, 2)
                .pattern("INI")
                .pattern("BDB")
                .pattern(" B ")
                .define('I', ItemTags.PLANKS)
                .define('N', Items.NOTE_BLOCK)
                .define('B', belt)
                .define('D', Items.DIAMOND)
                .unlockedBy("has_belt", has(belt))
                .save(out, recipeKey("wood_filter_conveyor_belt"));

        slopedAndFilterArm(out, "wood", belt, up, down, arm, filterArm);
    }

    private void metalRecipes(
            RecipeOutput out, String mat,
            ItemLike belt, ItemLike up, ItemLike down, ItemLike filter, ItemLike arm, ItemLike filterArm,
            ItemLike nugget, ItemLike ingot, int beltCount, ItemLike pressurePlate
    ) {
        // Conveyor belt (leather variant)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, belt, beltCount)
                .pattern("NLN")
                .pattern("I I")
                .define('N', nugget)
                .define('L', Items.LEATHER)
                .define('I', ingot)
                .unlockedBy("has_ingot", has(ingot))
                .save(out, recipeKey(mat + "_conveyor_belt_using_leather"));

        // Conveyor belt (dried kelp variant)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, belt, beltCount)
                .pattern("NLN")
                .pattern("I I")
                .define('N', nugget)
                .define('L', Items.DRIED_KELP)
                .define('I', ingot)
                .unlockedBy("has_ingot", has(ingot))
                .save(out, recipeKey(mat + "_conveyor_belt_using_dried_kelp"));

        // Robotic arm x2
        ShapedRecipeBuilder.shaped(items, RecipeCategory.REDSTONE, arm, 2)
                .pattern("SCS")
                .pattern(" B ")
                .pattern("PPP")
                .define('S', nugget)
                .define('B', ingot)
                .define('C', Items.COPPER_INGOT)
                .define('P', pressurePlate)
                .unlockedBy("has_ingot", has(ingot))
                .save(out, recipeKey(mat + "_robotic_arm"));

        // Filter conveyor belt x2 (corners are the ingot)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, filter, 2)
                .pattern("INI")
                .pattern("BDB")
                .pattern(" B ")
                .define('I', ingot)
                .define('N', Items.NOTE_BLOCK)
                .define('B', belt)
                .define('D', Items.DIAMOND)
                .unlockedBy("has_belt", has(belt))
                .save(out, recipeKey(mat + "_filter_conveyor_belt"));

        slopedAndFilterArm(out, mat, belt, up, down, arm, filterArm);
    }

    private void netheriteRecipes(RecipeOutput out) {
        ItemLike arm = ConveyorBelts.NETHERITE_ROBOTIC_ARM.get();
        ItemLike filterArm = ConveyorBelts.NETHERITE_FILTER_ROBOTIC_ARM.get();

        // Robotic arm x10
        ShapedRecipeBuilder.shaped(items, RecipeCategory.REDSTONE, arm, 10)
                .pattern("BCB")
                .pattern(" B ")
                .pattern("PPP")
                .define('B', Items.NETHERITE_INGOT)
                .define('C', Items.COPPER_INGOT)
                .define('P', Items.POLISHED_BLACKSTONE_PRESSURE_PLATE)
                .unlockedBy("has_netherite", has(Items.NETHERITE_INGOT))
                .save(out, recipeKey("netherite_robotic_arm"));

        // Filter robotic arm
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.REDSTONE, filterArm)
                .requires(arm)
                .requires(Items.DIAMOND)
                .unlockedBy("has_arm", has(arm))
                .save(out, recipeKey("netherite_filter_robotic_arm"));
    }

    // Recipes shared by every conveyor-belt material (sloped up/down, downgrade, filter arm)
    private void slopedAndFilterArm(
            RecipeOutput out, String mat,
            ItemLike belt, ItemLike up, ItemLike down, ItemLike arm, ItemLike filterArm
    ) {
        // Sloped up: belt -> sloped up
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, up)
                .pattern("B")
                .define('B', belt)
                .unlockedBy("has_belt", has(belt))
                .save(out, recipeKey(mat + "_sloped_conveyor_belt_up"));

        // Sloped down: sloped up -> sloped down
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, down)
                .pattern("B")
                .define('B', up)
                .unlockedBy("has_belt", has(up))
                .save(out, recipeKey(mat + "_sloped_conveyor_belt_down"));

        // Convert sloped down back to flat belt
        ShapedRecipeBuilder.shaped(items, RecipeCategory.TRANSPORTATION, belt)
                .pattern("B")
                .define('B', down)
                .unlockedBy("has_belt", has(down))
                .save(out, recipeKey(mat + "_conveyor_belt_using_down"));

        // Filter robotic arm: robotic arm + diamond
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.REDSTONE, filterArm)
                .requires(arm)
                .requires(Items.DIAMOND)
                .unlockedBy("has_arm", has(arm))
                .save(out, recipeKey(mat + "_filter_robotic_arm"));
    }

    private static ResourceKey<Recipe<?>> recipeKey(String path) {
        return ResourceKey.create(Registries.RECIPE, ConveyorBelts.id(path));
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
            return new ModRecipeProvider(registries, output);
        }

        @Override
        public String getName() {
            return "Conveyor Belts Recipes";
        }
    }
}
