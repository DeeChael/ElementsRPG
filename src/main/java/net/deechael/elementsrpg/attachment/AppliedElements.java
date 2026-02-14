package net.deechael.elementsrpg.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.application.ElementalApplication;
import net.deechael.elementsrpg.element.reaction.ElementalReaction;
import net.deechael.elementsrpg.registry.ElementsRPGRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class AppliedElements {

    public static final Codec<AppliedElements> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.unboundedMap(Element.CODEC, ElementalApplication.CODEC)
                            .fieldOf("applied_elements")
                            .forGetter(AppliedElements::getAppliedElements),
                    Codec.unboundedMap(Element.CODEC, Codec.doubleRange(0.0d, Double.MAX_VALUE))
                            .fieldOf("permanent_elements")
                            .forGetter(AppliedElements::getPermanentElements)
            ).apply(instance, AppliedElements::new)
    );

    private final Map<Holder<Element>, ElementalApplication> appliedElements = new HashMap<>();
    // 为了实现类似无相冰等元素生命，创建一个永久附带一定 gauge 的特定元素，为了拓展性设置为 map
    private final Map<Holder<Element>, Double> permanentElements = new HashMap<>();

    public AppliedElements() {
    }

    private AppliedElements(Map<Holder<Element>, ElementalApplication> appliedElements, Map<Holder<Element>, Double> permanentElements) {
        this.appliedElements.putAll(appliedElements);
        this.permanentElements.putAll(permanentElements);

    }

    // 计算附着 cd 应该在 applyElement 前，如果不计算附着 cd，会导致计算量过大，所以 cd 是必要的
    // TODO: 添加一个触发反应的事件方便第三方开发者使用
    public void applyElement(LivingEntity attacker, Holder<Element> element, double gauge) {
        if (attacker.level().isClientSide)
            return;
        this.applyElement0((ServerLevel) attacker.level(), element, gauge, reaction -> {
            // TODO: 触发反应效果
        });
    }

    // 比如进入水、岩浆、被雷劈等环境因素导致的附着
    public void applyElement(ServerLevel environment, Holder<Element> element, double gauge) {
        this.applyElement0(environment, element, gauge, reaction -> {
            // TODO
        });
    }

    public void tick(long nowTick) {
        this.appliedElements.forEach((element, application) -> application.tick(nowTick));
        appliedElements.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    private void applyElement0(ServerLevel level, Holder<Element> element, double gauge, Consumer<ElementalReaction> reactionTrigger) {
        final double initialGauge = gauge;
        Optional<Map.Entry<ElementalReaction, AppliedElement>> reaction = this.findReaction(level.registryAccess(), element);
        while (reaction.isPresent() && gauge > 0) {
            double appliedGauge;
            boolean reactedPermanent = false;
            if (reaction.get().getValue().applyTick() < 0) {
                reactedPermanent = true;
                appliedGauge = this.permanentElements.get(reaction.get().getValue().element());
            } else {
                appliedGauge = this.appliedElements.get(reaction.get().getValue().element()).getCurrentGauge();
            }
            double usedGauge = Math.min(appliedGauge, gauge);
            reactionTrigger.accept(reaction.get().getKey());
            if (!reactedPermanent) {
                this.appliedElements.get(reaction.get().getValue().element()).use(usedGauge);
            }
            gauge -= usedGauge;
            reaction = this.findReaction(level.registryAccess(), element);
        }
        if (gauge <= 0)
            return;
        this.ensureApplication(level, element, gauge);
        this.appliedElements.get(element)
                .reapply(initialGauge, level.getGameTime())
                .setCurrentGauge(gauge);
    }

    // TODO: 后续应该把所有可能触发的反应一起传回去，可以减少计算
    private Optional<Map.Entry<ElementalReaction, AppliedElement>> findReaction(RegistryAccess registryAccess, Holder<Element> element) {
        Registry<ElementalReaction> reactionRegistry = registryAccess.registryOrThrow(ElementsRPGRegistries.ELEMENTAL_REACTION);

        List<AppliedElement> elements = new ArrayList<>();

        for (Map.Entry<Holder<Element>, ElementalApplication> entry : this.appliedElements.entrySet()) {
            elements.add(
                    new AppliedElement(
                            entry.getKey(),
                            entry.getKey().value().definition().priority(),
                            entry.getValue().getInitialTick()
                    )
            );
        }

        for (Map.Entry<Holder<Element>, Double> entry : this.permanentElements.entrySet()) {
            elements.add(
                    new AppliedElement(
                            entry.getKey(),
                            entry.getKey().value().definition().priority(),
                            -1
                    )
            );
        }

        elements.sort(
                Comparator.comparingInt(AppliedElement::priority)
                        .reversed()
                        .thenComparingLong(AppliedElement::applyTick)
        );

        Map<ElementalReaction, AppliedElement> map = elements.stream()
                .flatMap(applied -> reactionRegistry.stream()
                        .filter(r -> r.canReaction(applied.element(), element))
                        .map(r -> Map.entry(r, applied)))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));

        Map<ElementalReaction, List<Map.Entry<ElementalReaction, AppliedElement>>> parentToChildren = map.entrySet().stream()
                .filter(e -> e.getKey().definition().parentReaction().isPresent())
                .collect(Collectors.groupingBy(e -> e.getKey().definition().parentReaction().get().reaction().value()));

        List<Map.Entry<ElementalReaction, AppliedElement>> reactions = new ArrayList<>();
        Set<ElementalReaction> processed = new HashSet<>();

        for (var entry : map.entrySet()) {
            ElementalReaction current = entry.getKey();
            if (processed.contains(current))
                continue;

            if (parentToChildren.containsKey(current)) {
                List<Map.Entry<ElementalReaction, AppliedElement>> children = parentToChildren.get(current);
                for (var child : children) {
                    if (!processed.contains(child.getKey())) {
                        reactions.add(child);
                        processed.add(child.getKey());
                    }
                }
            }

            if (!processed.contains(current)) {
                boolean hasParent = current.definition().parentReaction().isPresent();
                if (!hasParent) {
                    reactions.add(entry);
                    processed.add(current);
                }
            }
        }

        if (reactions.isEmpty())
            return Optional.empty();

        if (reactions.size() == 1) {
            if (reactions.getFirst()
                    .getKey()
                    .definition()
                    .parentReaction()
                    .isPresent()) // 如果有父反应，但是返回的列表里只有一个，说明父反应与子反应无关，不应该被触发
                return Optional.empty();
        }

        // TODO: 遍历判断子反应父反应

        return Optional.of(reactions.getFirst());
    }

    private void ensureApplication(ServerLevel level, Holder<Element> element, double gauge) {
        if (this.permanentElements.containsKey(element)) // 对于永久附着元素的生物，不进行附着刷新操作
            return;
        if (!this.appliedElements.containsKey(element))
            this.appliedElements.put(element, new ElementalApplication(element, gauge, level.getGameTime()));
    }

    private Map<Holder<Element>, ElementalApplication> getAppliedElements() {
        return appliedElements;
    }

    private Map<Holder<Element>, Double> getPermanentElements() {
        return permanentElements;
    }

}

record AppliedElement(Holder<Element> element, int priority, long applyTick) {
}
