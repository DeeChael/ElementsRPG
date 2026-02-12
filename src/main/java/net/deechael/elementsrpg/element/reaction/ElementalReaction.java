package net.deechael.elementsrpg.element.reaction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.reaction.effect.ElementalReactionComponentEffects;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;

public record ElementalReaction(
        Component description,
        ElementalReactionDefinition definition,
        DataComponentMap effects
) {

    public static final Codec<ElementalReaction> DIRECT_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ComponentSerialization.CODEC.fieldOf("description").forGetter(ElementalReaction::description),
                    ElementalReactionDefinition.CODEC.forGetter(ElementalReaction::definition),
                    ElementalReactionComponentEffects.CODEC.optionalFieldOf("effects", DataComponentMap.EMPTY)
                            .forGetter(ElementalReaction::effects)
            ).apply(instance, ElementalReaction::new)
    );

    public record ElementalReactionDefinition(
            TextColor color, // TODO: 用自实现的字体颜色渲染器，以实现月反应的渐变效果
            Holder<Element> primaryElement,
            Holder<Element> secondaryElement
    ) {

        public static final MapCodec<ElementalReactionDefinition> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        TextColor.CODEC.fieldOf("color").forGetter(ElementalReactionDefinition::color),
                        Element.CODEC.fieldOf("primary_element").forGetter(ElementalReactionDefinition::primaryElement),
                        Element.CODEC.fieldOf("secondary_element").forGetter(ElementalReactionDefinition::secondaryElement)
                ).apply(instance, ElementalReactionDefinition::new)
        );

    }

}
