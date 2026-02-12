package net.deechael.elementsrpg.element;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.element.reaction.ElementalReaction;
import net.deechael.elementsrpg.formula.CompiledFormula;
import net.deechael.elementsrpg.libs.exp4j.Expression;
import net.deechael.elementsrpg.libs.exp4j.ExpressionBuilder;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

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

    public final static CompiledFormula NO_DECAY_RATE = CompiledFormula.of("0", "taxed", "initial");
    public final static CompiledFormula DEFAULT_DECAY_RATE = CompiledFormula.of("taxed / (50 * initial + 140)", "taxed", "initial");

    public record ElementDefinition(
            Color color,
            HolderSet<EntityType<?>> immuneEntities,
            Holder<Attribute> bonusAttribute,
            Holder<Attribute> resistanceAttribute,
            boolean isAura,
            float auraTaxRate,
            boolean hasCooldown,
            CompiledFormula decayRateExpression // result unit should be: gauge/seconds
    ) {

        public final static MapCodec<ElementDefinition> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Color.CODEC.fieldOf("color").forGetter(ElementDefinition::color),
                        RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("immune_entities").forGetter(ElementDefinition::immuneEntities),
                        Attribute.CODEC.fieldOf("bonus_attribute").forGetter(ElementDefinition::bonusAttribute),
                        Attribute.CODEC.fieldOf("resistance_attribute").forGetter(ElementDefinition::resistanceAttribute),
                        Codec.BOOL.fieldOf("is_aura").forGetter(ElementDefinition::isAura),
                        Codec.floatRange(0.0f, 1.0f).fieldOf("aura_tax_rate").forGetter(ElementDefinition::auraTaxRate),
                        Codec.BOOL.fieldOf("has_internal_cooldown").forGetter(ElementDefinition::hasCooldown),
                        CompiledFormula.codec("taxed", "initial").fieldOf("decay_rate_expression").forGetter(ElementDefinition::decayRateExpression)
                ).apply(instance, ElementDefinition::new)
        );

    }

    public static class Builder {

        private Component description = null;
        private final ElementDefinition definition;

        public Builder(ElementDefinition definition) {
            this.definition = definition;
        }

        public Builder description(Component description) {
            this.description = description;
            return this;
        }

        public Element build(ResourceLocation location) {
            return new Element(this.description != null ? this.description : Component.translatable(Util.makeDescriptionId("element", location)), this.definition);
        }

    }

    public static ElementDefinition definition(
            Color color,
            HolderSet<EntityType<?>> immuneEntities,
            Holder<Attribute> bonusAttribute,
            Holder<Attribute> resistanceAttribute,
            boolean isAura,
            float auraTaxRate,
            boolean hasCooldown,
            CompiledFormula decayRateExpression
    ) {
        return new ElementDefinition(color, immuneEntities, bonusAttribute, resistanceAttribute, isAura, auraTaxRate, hasCooldown, decayRateExpression);
    }

    public static Builder element(ElementDefinition definition) {
        return new Builder(definition);
    }

}