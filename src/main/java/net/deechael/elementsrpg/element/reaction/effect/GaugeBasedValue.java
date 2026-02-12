package net.deechael.elementsrpg.element.reaction.effect;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.registry.ElementsRPGBuiltInRegistries;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Function;

/**
 * Gauge based value uses the gauge triggered reaction, not all gauge
 */
public interface GaugeBasedValue {
    
    Codec<GaugeBasedValue> DISPATCH_CODEC = ElementsRPGBuiltInRegistries.ELEMENTAL_REACTION_GAUGE_BASED_VALUE_TYPE.byNameCodec()
            .dispatch(GaugeBasedValue::codec, Function.identity());

    Codec<GaugeBasedValue> CODEC = Codec.either(GaugeBasedValue.Constant.CODEC, DISPATCH_CODEC)
            .xmap(either -> either.map(Function.identity(), Function.identity()),
                    (value) -> {
                        Either<Constant, GaugeBasedValue> either;
                        if (value instanceof GaugeBasedValue.Constant constant) {
                            either = Either.left(constant);
                        } else {
                            either = Either.right(value);
                        }
                        return either;
                    });

    double calculate(double gauge);

    MapCodec<? extends GaugeBasedValue> codec();

    record Constant(double value) implements GaugeBasedValue {

        public static final Codec<GaugeBasedValue.Constant> CODEC = Codec.DOUBLE.xmap(GaugeBasedValue.Constant::new, GaugeBasedValue.Constant::value);
        public static final MapCodec<GaugeBasedValue.Constant> TYPED_CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(Codec.DOUBLE.fieldOf("value").forGetter(GaugeBasedValue.Constant::value))
                        .apply(instance, GaugeBasedValue.Constant::new)
        );

        @Override
        public double calculate(double gauge) {
            return this.value;
        }

        @Override
        public MapCodec<GaugeBasedValue.Constant> codec() {
            return TYPED_CODEC;
        }

    }

    record Clamped(GaugeBasedValue value, double min, double max) implements GaugeBasedValue {

        public static final MapCodec<GaugeBasedValue.Clamped> CODEC = RecordCodecBuilder.<GaugeBasedValue.Clamped>mapCodec(
                        instance -> instance.group(
                                        GaugeBasedValue.CODEC.fieldOf("value").forGetter(GaugeBasedValue.Clamped::value),
                                        Codec.DOUBLE.fieldOf("min").forGetter(GaugeBasedValue.Clamped::min),
                                        Codec.DOUBLE.fieldOf("max").forGetter(GaugeBasedValue.Clamped::max)
                                )
                                .apply(instance, GaugeBasedValue.Clamped::new)
                )
                .validate(
                        clamped -> clamped.max <= clamped.min
                                ? DataResult.error(() -> "Max must be larger than min, min: " + clamped.min + ", max: " + clamped.max)
                                : DataResult.success(clamped)
                );

        @Override
        public double calculate(double gauge) {
            return Mth.clamp(this.value.calculate(gauge), this.min, this.max);
        }

        @Override
        public MapCodec<GaugeBasedValue.Clamped> codec() {
            return CODEC;
        }

    }

    record Fraction(GaugeBasedValue numerator, GaugeBasedValue denominator) implements GaugeBasedValue {
        public static final MapCodec<GaugeBasedValue.Fraction> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                GaugeBasedValue.CODEC.fieldOf("numerator").forGetter(GaugeBasedValue.Fraction::numerator),
                                GaugeBasedValue.CODEC.fieldOf("denominator").forGetter(GaugeBasedValue.Fraction::denominator)
                        )
                        .apply(instance, GaugeBasedValue.Fraction::new)
        );

        @Override
        public double calculate(double gauge) {
            double f = this.denominator.calculate(gauge);
            return f == 0.0F ? 0.0F : this.numerator.calculate(gauge) / f;
        }

        @Override
        public MapCodec<GaugeBasedValue.Fraction> codec() {
            return CODEC;
        }
    }

    record GaugesSquared(double added) implements GaugeBasedValue {
        
        public static final MapCodec<GaugesSquared> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(Codec.DOUBLE.fieldOf("added").forGetter(GaugesSquared::added))
                        .apply(instance, GaugesSquared::new)
        );

        @Override
        public double calculate(double gauge) {
            return Mth.square(gauge) + this.added;
        }

        @Override
        public MapCodec<GaugesSquared> codec() {
            return CODEC;
        }
    }
    
    record Linear(double base, double perGaugeAboveFirst) implements GaugeBasedValue {

        public static final MapCodec<Linear> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Codec.DOUBLE.fieldOf("base").forGetter(Linear::base),
                                Codec.DOUBLE.fieldOf("per_gauge_above_first").forGetter(Linear::perGaugeAboveFirst)
                        )
                        .apply(instance, Linear::new)
        );

        @Override
        public double calculate(double gauge) {
            return this.base + this.perGaugeAboveFirst * (gauge - 1);
        }

        @Override
        public MapCodec<Linear> codec() {
            return CODEC;
        }
    }

    static void register(DeferredRegister<MapCodec<? extends GaugeBasedValue>> registry) {
        registry.register("clamped", () -> Clamped.CODEC);
        registry.register("fraction", () -> Fraction.CODEC);
        registry.register("gauge_squared", () -> GaugesSquared.CODEC);
        registry.register("linear", () -> Linear.CODEC);
    }

    static Constant constant(double value) {
        return new Constant(value);
    }

    static Linear perGauge(double base, double perGaugeAfterFirst) {
        return new Linear(base, perGaugeAfterFirst);
    }

    static Linear perGauge(double value) {
        return perGauge(value, value);
    }

}
