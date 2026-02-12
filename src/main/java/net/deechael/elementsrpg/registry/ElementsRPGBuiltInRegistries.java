package net.deechael.elementsrpg.registry;

import com.mojang.serialization.MapCodec;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.reaction.effect.ElementalReactionValueEffect;
import net.deechael.elementsrpg.element.reaction.effect.GaugeBasedValue;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.neoforged.neoforge.registries.RegistryBuilder;

public final class ElementsRPGBuiltInRegistries {

    public final static Registry<DataComponentType<?>> ELEMENTAL_REACTION_COMPONENT_TYPE =
            new RegistryBuilder<>(ElementsRPGRegistries.ELEMENTAL_REACTION_COMPONENT_TYPE)
                    .sync(true)
                    .create();
    public static final Registry<MapCodec<? extends ElementalReactionValueEffect>> ELEMENTAL_REACTION_VALUE_EFFECT_TYPE =
            new RegistryBuilder<>(ElementsRPGRegistries.ELEMENTAL_REACTION_VALUE_EFFECT_TYPE)
                    .sync(true)
                    .create();
    public static final Registry<MapCodec<? extends GaugeBasedValue>> ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE =
            new RegistryBuilder<>(ElementsRPGRegistries.ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE)
                    .sync(true)
                    .create();

    private ElementsRPGBuiltInRegistries() {}

}
