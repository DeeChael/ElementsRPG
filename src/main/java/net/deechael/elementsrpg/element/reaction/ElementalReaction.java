package net.deechael.elementsrpg.element.reaction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.reaction.effect.ElementalReactionComponentEffects;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.*;

public record ElementalReaction(
        Component description,
        ElementalReactionDefinition definition,
        DataComponentMap effects
) {

    public final static Codec<ElementalReaction> DIRECT_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ComponentSerialization.CODEC.fieldOf("description").forGetter(ElementalReaction::description),
                    ElementalReactionDefinition.CODEC.forGetter(ElementalReaction::definition),
                    ElementalReactionComponentEffects.CODEC.optionalFieldOf("effects", DataComponentMap.EMPTY)
                            .forGetter(ElementalReaction::effects)
            ).apply(instance, ElementalReaction::new)
    );
    public final static Codec<Holder<ElementalReaction>> CODEC = RegistryFixedCodec.create(ElementsRPGRegistries.ELEMENTAL_REACTION);
    public final static StreamCodec<RegistryFriendlyByteBuf, Holder<ElementalReaction>> STREAM_CODEC = ByteBufCodecs.holderRegistry(ElementsRPGRegistries.ELEMENTAL_REACTION);

    public record ElementalReactionDefinition(
            Color color,
            Holder<Element> primaryElement,
            Holder<Element> secondaryElement,
            Optional<Holder<Element>> reactionAs, // 举例：冻结反应被视作冰元素
            Optional<ElementalReactionParentReaction> parentReaction // 为了实现月曜反应的覆盖
    ) {

        public final static MapCodec<ElementalReactionDefinition> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Color.CODEC.fieldOf("color").forGetter(ElementalReactionDefinition::color),
                        Element.CODEC.fieldOf("primary_element").forGetter(ElementalReactionDefinition::primaryElement),
                        Element.CODEC.fieldOf("secondary_element").forGetter(ElementalReactionDefinition::secondaryElement),
                        Element.CODEC.optionalFieldOf("reaction_as").forGetter(ElementalReactionDefinition::reactionAs),
                        ElementalReactionParentReaction.CODEC.codec().optionalFieldOf("parent_reaction").forGetter(ElementalReactionDefinition::parentReaction)

                ).apply(instance, ElementalReactionDefinition::new)
        );

    }

    public record ElementalReactionParentReaction(
            Holder<ElementalReaction> reaction
            // TODO: 添加覆盖的条件
    ) {

        public final static MapCodec<ElementalReactionParentReaction> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        // to avoid errors
                        Codec.lazyInitialized(() -> ElementalReaction.CODEC)
                                .fieldOf("reaction")
                                .forGetter(ElementalReactionParentReaction::reaction)
                ).apply(instance, ElementalReactionParentReaction::new)
        );

    }

    @SuppressWarnings("unchecked")
    public static class Builder {

        private Component description = null;
        private final ElementalReactionDefinition definition;
        private final Map<DataComponentType<?>, List<?>> effectLists = new HashMap<>();
        private final DataComponentMap.Builder effectMapBuilder = DataComponentMap.builder();

        public Builder(ElementalReactionDefinition definition) {
            this.definition = definition;
        }

        public Builder description(Component description) {
            this.description = description;
            return this;
        }

        public <E> Builder withEffect(DataComponentType<List<ConditionalEffect<E>>> componentType, E effect, LootItemCondition.Builder requirements) {
            this.getEffectsList(componentType).add(new ConditionalEffect<>(effect, Optional.of(requirements.build())));
            return this;
        }

        public <E> Builder withEffect(DataComponentType<List<ConditionalEffect<E>>> componentType, E effect) {
            this.getEffectsList(componentType).add(new ConditionalEffect<>(effect, Optional.empty()));
            return this;
        }

        private <E> List<E> getEffectsList(DataComponentType<List<E>> componentType) {
            return (List<E>) this.effectLists.computeIfAbsent(componentType, type -> {
                ArrayList<E> arraylist = new ArrayList<>();
                this.effectMapBuilder.set(componentType, arraylist);
                return arraylist;
            });
        }

        public ElementalReaction build(ResourceLocation location) {
            return new ElementalReaction(this.description != null ? this.description : Component.translatable(Util.makeDescriptionId("elemental_reaction", location)), this.definition, this.effectMapBuilder.build());
        }

    }

    public static ElementalReactionDefinition definition(
            Color color,
            Holder<Element> primaryElement,
            Holder<Element> secondaryElement,
            Holder<Element> reactionAs,
            ElementalReactionParentReaction parentReaction // 为了实现月曜反应的覆盖
    ) {
        return new ElementalReactionDefinition(color, primaryElement, secondaryElement, Optional.ofNullable(reactionAs), Optional.ofNullable(parentReaction));
    }

    public static Builder reaction(ElementalReactionDefinition definition) {
        return new Builder(definition);
    }

}
