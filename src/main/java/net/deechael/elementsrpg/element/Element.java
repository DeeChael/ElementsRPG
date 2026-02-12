package net.deechael.elementsrpg.element;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * This should be registered with datapack, instead of source code.
 * Based on net.minecraft.world.item.enchantment.Enchantment
 */
public record Element(
        Component description,
        ElementDefinition definition
) {

    public final static Codec<Element> DIRECT_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ComponentSerialization.CODEC.fieldOf("description").forGetter(Element::description),
                    ElementDefinition.CODEC.forGetter(Element::definition)
            ).apply(instance, Element::new)
    );
    public final static Codec<Holder<Element>> CODEC = RegistryFixedCodec.create(ElementsRPGRegistries.ELEMENT);
    public final static StreamCodec<RegistryFriendlyByteBuf, Holder<Element>> STREAM_CODEC = ByteBufCodecs.holderRegistry(ElementsRPGRegistries.ELEMENT);

    public record ElementDefinition(
            TextColor color,
            boolean isAura,
            float auraTaxRate,
            boolean hasCooldown
    ) {
        public final static MapCodec<ElementDefinition> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        TextColor.CODEC.fieldOf("color").forGetter(ElementDefinition::color),
                        Codec.BOOL.fieldOf("is_aura").forGetter(ElementDefinition::isAura),
                        Codec.FLOAT.fieldOf("aura_tax_rate").forGetter(ElementDefinition::auraTaxRate),
                        Codec.BOOL.fieldOf("has_internal_cooldown").forGetter(ElementDefinition::hasCooldown)
                ).apply(instance, ElementDefinition::new)
        );

    }

    public static class Builder {

        private final ElementDefinition definition;

        public Builder(ElementDefinition definition) {
            this.definition = definition;
        }

        public Element build(ResourceLocation location) {
            return new Element(Component.translatable(Util.makeDescriptionId("element", location)), this.definition);
        }

    }

    public static ElementDefinition definition(
            TextColor color,
            boolean isAura,
            float auraTaxRate,
            boolean hasCooldown
    ) {
        return new ElementDefinition(color, isAura, auraTaxRate, hasCooldown);
    }

    public static Builder element(ElementDefinition definition) {
        return new Builder(definition);
    }

}