package net.deechael.elementsrpg.registry;

import net.deechael.elementsrpg.element.Element;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.RegistryBuilder;

public final class ElementsRPGBuiltInRegistries {

    public final static Registry<DataComponentType<?>> ELEMENTAL_REACTION_COMPONENT_TYPE =
            new RegistryBuilder<>(ElementsRPGRegistries.ELEMENTAL_REACTION_COMPONENT_TYPE)
                    .sync(true)
                    .create();

    private ElementsRPGBuiltInRegistries() {}

}
