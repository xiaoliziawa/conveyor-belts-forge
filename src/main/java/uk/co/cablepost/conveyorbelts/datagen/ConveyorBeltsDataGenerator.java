package uk.co.cablepost.conveyorbelts.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

public final class ConveyorBeltsDataGenerator {
    private ConveyorBeltsDataGenerator() {
    }

    public static void gatherData(GatherDataEvent.Server event) {
        PackOutput packOutput = event.getGenerator().getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        event.addProvider(new ModRecipeProvider.Runner(packOutput, lookupProvider));
    }
}
