package net.deechael.elementsrpg.element.reaction.effect;

import com.mojang.serialization.Codec;
import net.deechael.elementsrpg.registry.ElementsRPGBuiltInRegistries;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class ElementalReactionComponentEffects {

    public final static Codec<DataComponentType<?>> COMPONENT_CODEC = Codec.lazyInitialized(ElementsRPGBuiltInRegistries.ELEMENTAL_REACTION_COMPONENT_TYPE::byNameCodec);
    public final static Codec<DataComponentMap> CODEC = DataComponentMap.makeCodec(COMPONENT_CODEC);

    public final static Supplier<DataComponentType<List<ConditionalEffect<ElementalReactionValueEffect>>>> DAMAGE = register(
            "damage", builder -> builder.persistent(ConditionalEffect.codec(ElementalReactionValueEffect.CODEC, LootContextParamSets.ENCHANTED_DAMAGE).listOf())
    );

    public static void register() {
        // Just to initialize fields
    }

    private static <T> Supplier<DataComponentType<T>> register(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return ElementsRPGRegistries.REGISTER_ELEMENTAL_REACTION_COMPONENT_TYPE.register(name, () -> operator.apply(DataComponentType.builder()).build());
    }

}
