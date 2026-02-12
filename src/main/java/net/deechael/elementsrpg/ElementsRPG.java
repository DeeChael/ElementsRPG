package net.deechael.elementsrpg;

import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.Elements;
import net.deechael.elementsrpg.element.reaction.effect.ElementalReactionComponentEffects;
import net.deechael.elementsrpg.registry.ElementsRPGBuiltInRegistries;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Mod(Constants.MOD_ID)
public class ElementsRPG {

    public ElementsRPG(IEventBus bus, ModContainer container) {
        bus.addListener(ElementsRPG::onGatherData);
        bus.addListener(ElementsRPG::onNewRegistry);
        bus.addListener(ElementsRPG::onDataPackRegistryNewRegistry);

        ElementalReactionComponentEffects.register(bus);
    }

    public static void onGatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        generator.addProvider(
                event.includeServer(),
                new DatapackBuiltinEntriesProvider(
                        output,
                        registries,
                        new RegistrySetBuilder()
                                .add(ElementsRPGRegistries.ELEMENT, Elements::bootstrap),
                        Set.of(Constants.MOD_ID)
                )
        );
    }

    private static void onNewRegistry(NewRegistryEvent event) {
        event.register(ElementsRPGBuiltInRegistries.ELEMENTAL_REACTION_COMPONENT_TYPE);
    }

    private static void onDataPackRegistryNewRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(
                ElementsRPGRegistries.ELEMENT,
                Element.DIRECT_CODEC,
                Element.DIRECT_CODEC
        );
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, path);
    }

}
