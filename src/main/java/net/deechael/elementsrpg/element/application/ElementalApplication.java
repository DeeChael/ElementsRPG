package net.deechael.elementsrpg.element.application;

import net.deechael.elementsrpg.element.Element;
import net.minecraft.core.Holder;

public class ElementalApplication {

    private final double initialGauge;
    private double gauge;

    public ElementalApplication(Holder<Element> element, double initialGauge) {
        this.initialGauge = initialGauge;
        this.gauge = initialGauge;
    }

}
