package net.deechael.elementsrpg.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.element.Element;
import net.deechael.elementsrpg.element.application.ElementalApplication;
import net.minecraft.core.Holder;

import java.util.HashMap;
import java.util.Map;

public class AppliedElements {

    public static final Codec<AppliedElements> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.unboundedMap(Element.CODEC, ElementalApplication.CODEC)
                            .fieldOf("applied_elements")
                            .forGetter(AppliedElements::getAppliedElements)
            ).apply(instance, AppliedElements::new)
    );

    private final Map<Holder<Element>, ElementalApplication> appliedElements = new HashMap<>();

    public AppliedElements() {
    }

    private AppliedElements(Map<Holder<Element>, ElementalApplication> appliedElements) {
        this.appliedElements.putAll(appliedElements);
    }

    public void tick(long nowTick) {
        this.appliedElements.forEach((element, application) -> application.tick(nowTick));
        appliedElements.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }

    private Map<Holder<Element>, ElementalApplication> getAppliedElements() {
        return appliedElements;
    }

}
