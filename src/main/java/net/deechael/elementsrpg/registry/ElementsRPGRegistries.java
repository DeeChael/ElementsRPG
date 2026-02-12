package net.deechael.elementsrpg.registry;

import com.mojang.serialization.MapCodec;
import net.deechael.elementsrpg.Constants;
import net.deechael.elementsrpg.ElementsRPG;
import net.deechael.elementsrpg.attachment.ElementsRPGAttachmentTypes;
import net.deechael.elementsrpg.attribute.ElementsRPGAttributes;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.reaction.ElementalReaction;
import net.deechael.elementsrpg.element.reaction.effect.ElementalReactionComponentEffects;
import net.deechael.elementsrpg.element.reaction.effect.ElementalReactionValueEffect;
import net.deechael.elementsrpg.element.reaction.effect.GaugeBasedValue;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ElementsRPGRegistries {

    public final static ResourceKey<Registry<Element>> ELEMENT = createRegistryKey("element");
    public final static ResourceKey<Registry<ElementalReaction>> ELEMENTAL_REACTION = createRegistryKey("elemental_reaction");
    public final static ResourceKey<Registry<DataComponentType<?>>> ELEMENTAL_REACTION_COMPONENT_TYPE = createRegistryKey("elemental_reaction_effect_component_type");
    public final static ResourceKey<Registry<MapCodec<? extends ElementalReactionValueEffect>>> ELEMENTAL_REACTION_VALUE_EFFECT_TYPE = createRegistryKey("elemental_reaction_value_effect_type");
    public final static ResourceKey<Registry<MapCodec<? extends GaugeBasedValue>>> ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE = createRegistryKey("elemental_reaction_gauge_based_value_type");

    public static void register(IEventBus bus) {
        // Register mod registry entries
        ElementalReactionValueEffect.register(REGISTER_ELEMENTAL_REACTION_VALUE_EFFECT_TYPE);
        GaugeBasedValue.register(REGISTER_ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE);

        // Initialize fields only
        ElementsRPGAttributes.register();
        ElementsRPGAttachmentTypes.register();
        ElementalReactionComponentEffects.register();

        // Register into core
        REGISTER_ATTRIBUTE.register(bus);
        REGISTER_ATTACHMENT_TYPE.register(bus);
        REGISTER_ELEMENTAL_REACTION_COMPONENT_TYPE.register(bus);
        REGISTER_ELEMENTAL_REACTION_VALUE_EFFECT_TYPE.register(bus);
        REGISTER_ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE.register(bus);
    }

    // Vanilla registries
    public final static DeferredRegister<Attribute> REGISTER_ATTRIBUTE = DeferredRegister.create(
            Registries.ATTRIBUTE,
            Constants.MOD_ID
    );
    public final static DeferredRegister<AttachmentType<?>> REGISTER_ATTACHMENT_TYPE = DeferredRegister.create(
            NeoForgeRegistries.Keys.ATTACHMENT_TYPES,
            Constants.MOD_ID
    );

    // Mod registries
    public final static DeferredRegister<DataComponentType<?>> REGISTER_ELEMENTAL_REACTION_COMPONENT_TYPE = DeferredRegister.create(
            ELEMENTAL_REACTION_COMPONENT_TYPE,
            Constants.MOD_ID
    );
    private final static DeferredRegister<MapCodec<? extends ElementalReactionValueEffect>> REGISTER_ELEMENTAL_REACTION_VALUE_EFFECT_TYPE = DeferredRegister.create(
            ELEMENTAL_REACTION_VALUE_EFFECT_TYPE,
            Constants.MOD_ID
    );
    private final static DeferredRegister<MapCodec<? extends GaugeBasedValue>> REGISTER_ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE = DeferredRegister.create(
            ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE,
            Constants.MOD_ID
    );

    private static <T> ResourceKey<Registry<T>> createRegistryKey(String name) {
        return ResourceKey.createRegistryKey(ElementsRPG.id(name));
    }

}
