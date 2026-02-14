package net.deechael.elementsrpg.element.application;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.element.Element;
import net.minecraft.core.Holder;

public class ElementalApplication {

    public static final Codec<ElementalApplication> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Element.CODEC.fieldOf("element").forGetter(ElementalApplication::getElement),
                    Codec.DOUBLE.fieldOf("initial_gauge").forGetter(ElementalApplication::getInitialGauge),
                    Codec.LONG.fieldOf("initial_tick").forGetter(ElementalApplication::getInitialTick),
                    Codec.DOUBLE.fieldOf("max_gauge").forGetter(ElementalApplication::getMaxGauge),
                    Codec.DOUBLE.fieldOf("current_gauge").forGetter(ElementalApplication::getCurrentGauge),
                    Codec.LONG.fieldOf("last_tick").forGetter(ElementalApplication::getLastTick)
            ).apply(instance, ElementalApplication::new)
    );

    private final Holder<Element> element;
    private final double initialGauge;
    private final double decayRate;
    private final long initialTick;

    private double maxGauge;
    private double gauge;
    private long lastTick;

    public ElementalApplication(Holder<Element> element, double initialGauge, long initialTick) {
        this.element = element;
        this.initialGauge = initialGauge;
        this.initialTick = initialTick;

        this.maxGauge = initialGauge;
        this.gauge = initialGauge * element.value().definition().auraTaxRate();
        this.lastTick = initialTick;

        this.decayRate = element.value().definition().decayRateExpression().expression()
                .setVariable("taxed", this.gauge)
                .setVariable("initial", this.initialGauge)
                .evaluate();
    }

    private ElementalApplication(Holder<Element> element, double initialGauge, long initialTick, double maxGauge, double currentGauge, long lastTick) {
        this.element = element;
        this.initialGauge = initialGauge;
        this.initialTick = initialTick;
        this.lastTick = lastTick;

        this.maxGauge = maxGauge;
        this.gauge = currentGauge;

        this.decayRate = element.value().definition().decayRateExpression().expression()
                .setVariable("taxed", this.initialGauge * element.value().definition().auraTaxRate())
                .setVariable("initial", this.initialGauge)
                .evaluate();
    }

    public Holder<Element> getElement() {
        return element;
    }

    public double getInitialGauge() {
        return initialGauge;
    }

    public long getInitialTick() {
        return initialTick;
    }

    public double getMaxGauge() {
        return maxGauge;
    }

    public double getCurrentGauge() {
        return gauge;
    }

    public long getLastTick() {
        return lastTick;
    }

    public ElementalApplication setCurrentGauge(double gauge) {
        this.gauge = gauge;
        return this;
    }

    public double getDecayRate() {
        return decayRate;
    }

    public ElementalApplication use(double gauge) {
        this.gauge -= gauge;
        return this;
    }

    public void tick(long nowTick) {
        this.gauge -= (nowTick - this.lastTick) * this.decayRate;
        this.lastTick = nowTick;
    }

    public ElementalApplication reapply(double gauge, long nowTick) {
        this.maxGauge = Math.max(this.maxGauge, gauge);
        this.gauge = gauge * this.element.value().definition().auraTaxRate();
        this.lastTick = nowTick;
        return this;
    }

    public boolean isEmpty() {
        return this.gauge <= 0;
    }

}
