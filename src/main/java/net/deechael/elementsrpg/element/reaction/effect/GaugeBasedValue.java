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

    float calculate(int gauge);

    MapCodec<? extends GaugeBasedValue> codec();

    record Constant(float value) implements GaugeBasedValue {

        public static final Codec<GaugeBasedValue.Constant> CODEC = Codec.FLOAT.xmap(GaugeBasedValue.Constant::new, GaugeBasedValue.Constant::value);
        public static final MapCodec<GaugeBasedValue.Constant> TYPED_CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(Codec.FLOAT.fieldOf("value").forGetter(GaugeBasedValue.Constant::value))
                        .apply(instance, GaugeBasedValue.Constant::new)
        );

        @Override
        public float calculate(int gauge) {
            return this.value;
        }

        @Override
        public MapCodec<GaugeBasedValue.Constant> codec() {
            return TYPED_CODEC;
        }

    }

    record Clamped(GaugeBasedValue value, float min, float max) implements GaugeBasedValue {

        public static final MapCodec<GaugeBasedValue.Clamped> CODEC = RecordCodecBuilder.<GaugeBasedValue.Clamped>mapCodec(
                        instance -> instance.group(
                                        GaugeBasedValue.CODEC.fieldOf("value").forGetter(GaugeBasedValue.Clamped::value),
                                        Codec.FLOAT.fieldOf("min").forGetter(GaugeBasedValue.Clamped::min),
                                        Codec.FLOAT.fieldOf("max").forGetter(GaugeBasedValue.Clamped::max)
                                )
                                .apply(instance, GaugeBasedValue.Clamped::new)
                )
                .validate(
                        clamped -> clamped.max <= clamped.min
                                ? DataResult.error(() -> "Max must be larger than min, min: " + clamped.min + ", max: " + clamped.max)
                                : DataResult.success(clamped)
                );

        @Override
        public float calculate(int gauge) {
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
        public float calculate(int gauge) {
            float f = this.denominator.calculate(gauge);
            return f == 0.0F ? 0.0F : this.numerator.calculate(gauge) / f;
        }

        @Override
        public MapCodec<GaugeBasedValue.Fraction> codec() {
            return CODEC;
        }
    }

    record GaugesSquared(float added) implements GaugeBasedValue {
        
        public static final MapCodec<GaugesSquared> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(Codec.FLOAT.fieldOf("added").forGetter(GaugesSquared::added))
                        .apply(instance, GaugesSquared::new)
        );

        @Override
        public float calculate(int gauge) {
            return (float) Mth.square(gauge) + this.added;
        }

        @Override
        public MapCodec<GaugesSquared> codec() {
            return CODEC;
        }
    }
    
    record Linear(float base, float perGaugeAboveFirst) implements GaugeBasedValue {

        public static final MapCodec<Linear> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Codec.FLOAT.fieldOf("base").forGetter(Linear::base),
                                Codec.FLOAT.fieldOf("per_gauge_above_first").forGetter(Linear::perGaugeAboveFirst)
                        )
                        .apply(instance, Linear::new)
        );

        @Override
        public float calculate(int gauge) {
            return this.base + this.perGaugeAboveFirst * (float) (gauge - 1);
        }

        @Override
        public MapCodec<Linear> codec() {
            return CODEC;
        }
    }

     record Lookup(List<Float> values, GaugeBasedValue fallback) implements GaugeBasedValue {

        public static final MapCodec<Lookup> CODEC = RecordCodecBuilder.mapCodec(
                instance -> instance.group(
                                Codec.FLOAT.listOf().fieldOf("values").forGetter(Lookup::values),
                                GaugeBasedValue.CODEC.fieldOf("fallback").forGetter(Lookup::fallback)
                        )
                        .apply(instance, Lookup::new)
        );

        @Override
        public float calculate(int gauge) {
            return gauge <= this.values.size() ? this.values.get(gauge - 1) : this.fallback.calculate(gauge);
        }

        @Override
        public MapCodec<Lookup> codec() {
            return CODEC;
        }

    }

    static void register(DeferredRegister<MapCodec<? extends GaugeBasedValue>> registry) {
        registry.register("clamped", () -> Clamped.CODEC);
        registry.register("fraction", () -> Fraction.CODEC);
        registry.register("gauge_squared", () -> GaugesSquared.CODEC);
        registry.register("linear", () -> Linear.CODEC);
        registry.register("lookup", () -> Lookup.CODEC);
    }

    static Constant constant(float value) {
        return new Constant(value);
    }

    static Linear perGauge(float base, float perGaugeAfterFirst) {
        return new Linear(base, perGaugeAfterFirst);
    }

    static Linear perGauge(float value) {
        return perGauge(value, value);
    }

    static Lookup lookup(List<Float> values, GaugeBasedValue fallback) {
        return new Lookup(values, fallback);
    }

}
