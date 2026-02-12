package net.deechael.genshinelements;

import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.deechael.genshinelements.element.GIElementalReactions;
import net.deechael.genshinelements.element.GIElements;
import net.deechael.genshinelements.entity.GIAttributes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

// This will be separated out when ths ElementsRPG base is released
// @Mod(GIConstants.MOD_ID)
public class GenshinElements {

    public GenshinElements(IEventBus bus, ModContainer container) {
        bus.addListener(GenshinElements::onGatherData);

        GIAttributes.register(bus);
    }

    private static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        generator.addProvider(
                event.includeServer(),
                new DatapackBuiltinEntriesProvider(
                        output,
                        registries,
                        new RegistrySetBuilder()
                                .add(ElementsRPGRegistries.ELEMENT, GIElements::bootstrap)
                                .add(ElementsRPGRegistries.ELEMENTAL_REACTION, GIElementalReactions::bootstrap),
                        Set.of(GIConstants.MOD_ID)
                )
        );
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(GIConstants.MOD_ID, path);
    }

}
