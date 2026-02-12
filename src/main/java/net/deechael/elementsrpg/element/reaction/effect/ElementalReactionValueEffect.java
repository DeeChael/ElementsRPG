package net.deechael.elementsrpg.element.reaction.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.registry.ElementsRPGBuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Function;

public interface ElementalReactionValueEffect {

    Codec<ElementalReactionValueEffect> CODEC = ElementsRPGBuiltInRegistries.ELEMENTAL_REACTION_VALUE_EFFECT_TYPE.byNameCodec()
            .dispatch(ElementalReactionValueEffect::codec, Function.identity());

    double process(double gauge, RandomSource random, double value);

    MapCodec<? extends ElementalReactionValueEffect> codec();

    record AddValue(GaugeBasedValue value) implements ElementalReactionValueEffect {

        public static final MapCodec<AddValue> CODEC = RecordCodecBuilder.mapCodec((instance) ->
                instance.group(GaugeBasedValue.CODEC.fieldOf("value").forGetter(AddValue::value))
                        .apply(instance, AddValue::new)
        );

        public double process(double gauge, RandomSource random, double value) {
            return value + this.value.calculate(gauge);
        }

        public MapCodec<AddValue> codec() {
            return CODEC;
        }
    }

    record MultiplyValue(GaugeBasedValue factor) implements ElementalReactionValueEffect {

        public static final MapCodec<MultiplyValue> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(GaugeBasedValue.CODEC.fieldOf("factor").forGetter(MultiplyValue::factor))
                                .apply(instance, MultiplyValue::new)
        );

        @Override
        public double process(double gauge, RandomSource random, double value) {
            return value * this.factor.calculate(gauge);
        }

        @Override
        public MapCodec<MultiplyValue> codec() {
            return CODEC;
        }

    }

    record AllOf(List<ElementalReactionValueEffect> effects) implements ElementalReactionValueEffect {

        public static final MapCodec<AllOf> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(ElementalReactionValueEffect.CODEC.listOf()
                        .fieldOf("effects")
                        .forGetter(AllOf::effects)
                ).apply(instance, AllOf::new)
        );

        @Override
        public double process(double gauge, RandomSource random, double value) {
            for (ElementalReactionValueEffect effect : this.effects) {
                value = effect.process(gauge, random, value);
            }
            return value;
        }

        @Override
        public MapCodec<AllOf> codec() {
            return CODEC;
        }
    }

    record RemoveBinomial(GaugeBasedValue chance) implements ElementalReactionValueEffect {

        public static final MapCodec<RemoveBinomial> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(GaugeBasedValue.CODEC.fieldOf("chance").forGetter(RemoveBinomial::chance))
                        .apply(instance, RemoveBinomial::new)
        );

        @Override
        public double process(double gauge, RandomSource random, double value) {
            double f = this.chance.calculate(gauge);
            int i = 0;

            for (int j = 0; (float)j < value; j++) {
                if (random.nextFloat() < f) {
                    i++;
                }
            }

            return value - (float)i;
        }

        @Override
        public MapCodec<RemoveBinomial> codec() {
            return CODEC;
        }

    }

    record SetValue(GaugeBasedValue value) implements ElementalReactionValueEffect {

        public static final MapCodec<SetValue> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(GaugeBasedValue.CODEC.fieldOf("value").forGetter(SetValue::value))
                        .apply(instance, SetValue::new)
        );

        @Override
        public double process(double gauge, RandomSource random, double value) {
            return this.value.calculate(gauge);
        }

        @Override
        public MapCodec<SetValue> codec() {
            return CODEC;
        }

    }

    static void register(DeferredRegister<MapCodec<? extends ElementalReactionValueEffect>> registry) {
        registry.register("add", () -> AddValue.CODEC);
        registry.register("multiply", () -> MultiplyValue.CODEC);
        registry.register("all_of", () -> AllOf.CODEC);
        registry.register("remove_binomial", () -> RemoveBinomial.CODEC);
        registry.register("set", () -> SetValue.CODEC);
    }

}
