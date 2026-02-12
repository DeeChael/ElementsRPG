package net.deechael.elementsrpg.element.reaction.effect;

import com.mojang.serialization.Codec;
import net.deechael.elementsrpg.Constants;
import net.deechael.elementsrpg.registry.ElementsRPGBuiltInRegistries;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ElementalReactionComponentEffects {

    public final static Codec<DataComponentType<?>> COMPONENT_CODEC = Codec.lazyInitialized(ElementsRPGBuiltInRegistries.ELEMENTAL_REACTION_COMPONENT_TYPE::byNameCodec);
    public final static Codec<DataComponentMap> CODEC = DataComponentMap.makeCodec(COMPONENT_CODEC);

    private final static DeferredRegister<DataComponentType<?>> REGISTRY = DeferredRegister.create(ElementsRPGRegistries.ELEMENTAL_REACTION_COMPONENT_TYPE, Constants.MOD_ID);

    public static void register(IEventBus bus) {
        REGISTRY.register(bus);
    }

}
