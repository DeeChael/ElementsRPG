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
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.*;

public record ElementalReaction(
        Component description,
        ElementalReactionDefinition definition,
        DataComponentMap effects,
        Optional<DataComponentMap> reversedEffects
) {

    public final static Codec<ElementalReaction> DIRECT_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    ComponentSerialization.CODEC.fieldOf("description").forGetter(ElementalReaction::description),
                    ElementalReactionDefinition.CODEC.forGetter(ElementalReaction::definition),
                    ElementalReactionComponentEffects.CODEC.optionalFieldOf("effects", DataComponentMap.EMPTY)
                            .forGetter(ElementalReaction::effects),
                    ElementalReactionComponentEffects.CODEC.optionalFieldOf("reversed_effects")
                            .forGetter(ElementalReaction::reversedEffects)
            ).apply(instance, ElementalReaction::new)
    );
    public final static Codec<Holder<ElementalReaction>> CODEC = RegistryFixedCodec.create(ElementsRPGRegistries.ELEMENTAL_REACTION);
    public final static StreamCodec<RegistryFriendlyByteBuf, Holder<ElementalReaction>> STREAM_CODEC = ByteBufCodecs.holderRegistry(ElementsRPGRegistries.ELEMENTAL_REACTION);

    public boolean canReaction(Holder<Element> first, Holder<Element> second) {
        return (Objects.equals(first, this.definition.primaryElement) && Objects.equals(second, this.definition.secondaryElement)) ||
                (Objects.equals(second, this.definition.primaryElement) && Objects.equals(first, this.definition.secondaryElement) && this.definition.reversible);
    }

    public void attackEffect() {

    }

    public record ElementalReactionDefinition(
            Color color,
            Holder<Element> primaryElement,
            Holder<Element> secondaryElement,
            int priority,
            boolean reversible, // 允许逆向反应，一般来说是允许的
            Optional<Holder<Element>> reactionAs, // 举例：冻结反应被视作冰元素
            Optional<ElementalReactionParentReaction> parentReaction // 为了实现月曜反应的覆盖
    ) {

        public final static MapCodec<ElementalReactionDefinition> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(
                        Color.CODEC.fieldOf("color").forGetter(ElementalReactionDefinition::color),
                        Element.CODEC.fieldOf("primary_element").forGetter(ElementalReactionDefinition::primaryElement),
                        Element.CODEC.fieldOf("secondary_element").forGetter(ElementalReactionDefinition::secondaryElement),
                        Codec.INT.fieldOf("priority").forGetter(ElementalReactionDefinition::priority),
                        Codec.BOOL.fieldOf("reversible").forGetter(ElementalReactionDefinition::reversible),
                        Element.CODEC.optionalFieldOf("reaction_as").forGetter(ElementalReactionDefinition::reactionAs),
                        ElementalReactionParentReaction.CODEC.codec().optionalFieldOf("parent_reaction").forGetter(ElementalReactionDefinition::parentReaction)

                ).apply(instance, ElementalReactionDefinition::new)
        );

    }

    public record ElementalReactionParentReaction(
            Holder<ElementalReaction> reaction
            // TODO: 添加覆盖的条件判断，此处需要让数据包的可判断能力更强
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
        private boolean hasReversed = false;
        private final Map<DataComponentType<?>, List<?>> reveredEffectList = new HashMap<>();
        private final DataComponentMap.Builder reversedEffectMapBuilder = DataComponentMap.builder();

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

        public <E> Builder withReversedEffect(DataComponentType<List<ConditionalEffect<E>>> componentType, E effect, LootItemCondition.Builder requirements) {
            this.hasReversed = true;
            this.getReversedEffectsList(componentType).add(new ConditionalEffect<>(effect, Optional.of(requirements.build())));
            return this;
        }

        public <E> Builder withReversedEffect(DataComponentType<List<ConditionalEffect<E>>> componentType, E effect) {
            this.hasReversed = true;
            this.getReversedEffectsList(componentType).add(new ConditionalEffect<>(effect, Optional.empty()));
            return this;
        }

        private <E> List<E> getEffectsList(DataComponentType<List<E>> componentType) {
            return (List<E>) this.effectLists.computeIfAbsent(componentType, type -> {
                ArrayList<E> arraylist = new ArrayList<>();
                this.effectMapBuilder.set(componentType, arraylist);
                return arraylist;
            });
        }

        private <E> List<E> getReversedEffectsList(DataComponentType<List<E>> componentType) {
            return (List<E>) this.effectLists.computeIfAbsent(componentType, type -> {
                ArrayList<E> arraylist = new ArrayList<>();
                this.effectMapBuilder.set(componentType, arraylist);
                return arraylist;
            });
        }

        public ElementalReaction build(ResourceLocation location) {
            return new ElementalReaction(
                    this.description != null ? this.description : Component.translatable(Util.makeDescriptionId("elemental_reaction", location)),
                    this.definition,
                    this.effectMapBuilder.build(),
                    Optional.ofNullable(this.hasReversed ? this.reversedEffectMapBuilder.build() : null)
            );
        }

    }

    public static ElementalReactionDefinition definition(
            Color color,
            Holder<Element> primaryElement,
            Holder<Element> secondaryElement,
            int priority,
            boolean reversible,
            Holder<Element> reactionAs,
            ElementalReactionParentReaction parentReaction // 为了实现月曜反应的覆盖
    ) {
        return new ElementalReactionDefinition(color, primaryElement, secondaryElement, priority, reversible, Optional.ofNullable(reactionAs), Optional.ofNullable(parentReaction));
    }

    public static Builder reaction(ElementalReactionDefinition definition) {
        return new Builder(definition);
    }

}
