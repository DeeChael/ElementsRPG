package net.deechael.elementsrpg.registry;

import net.deechael.elementsrpg.Constants;
import net.deechael.elementsrpg.ElementsRPG;
import net.deechael.elementsrpg.element.Element;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ElementsRPGRegistries {

    public final static ResourceKey<Registry<Element>> ELEMENT = ResourceKey.createRegistryKey(ElementsRPG.id("element"));
    public static final ResourceKey<Registry<DataComponentType<?>>> ELEMENTAL_REACTION_COMPONENT_TYPE = ResourceKey.createRegistryKey(ElementsRPG.id("elemental_reaction_effect_component_type"));

}
