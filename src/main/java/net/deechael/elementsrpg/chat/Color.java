package net.deechael.elementsrpg.chat;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

public interface Color {

    Codec<Color> CODEC = Codec.either(Rgba.CODEC, Gradient.CODEC)
            .xmap(
                    either -> either.map(rgba -> rgba, gradient -> gradient),
                    color -> {
                        if (color instanceof Rgba rgba) return Either.left(rgba);
                        if (color instanceof Gradient gradient) return Either.right(gradient);
                        throw new IllegalStateException("Unknown color type: " + color);
                    }
            );

    Rgba BLACK = fromRgb(0);
    Rgba DARK_BLUE = fromRgb(170);
    Rgba DARK_GREEN = fromRgb(43520);
    Rgba DARK_AQUA = fromRgb(43690);
    Rgba DARK_RED = fromRgb(11141120);
    Rgba DARK_PURPLE = fromRgb(11141290);
    Rgba GOLD = fromRgb(16755200);
    Rgba GRAY = fromRgb(11184810);
    Rgba DARK_GRAY = fromRgb(5592405);
    Rgba BLUE = fromRgb(5592575);
    Rgba GREEN = fromRgb(5635925);
    Rgba AQUA = fromRgb(5636095);
    Rgba RED = fromRgb(16733525);
    Rgba LIGHT_PURPLE = fromRgb(16733695);
    Rgba YELLOW = fromRgb(16777045);
    Rgba WHITE = fromRgb(16777215);

    static Rgba fromRgb(int packedRgb) {
        return new Rgba(
                (packedRgb >> 16) & 0xFF,
                (packedRgb >> 8) & 0xFF,
                packedRgb & 0xFF,
                255
        );
    }

    static Rgba fromRgb(int r, int g, int b) {
        return new Rgba(r, g, b, 255);
    }

    static Rgba fromRgba(int r, int g, int b, int a) {
        return new Rgba(r, g, b, a);
    }

    static Rgba fromHex(String hex) {
        if (hex == null || !hex.startsWith("#")) {
            throw new IllegalArgumentException("Not hex color");
        }

        String colorStr = hex.substring(1);
        int len = colorStr.length();

        if (!colorStr.matches("^[0-9a-fA-F]+$") || (len != 6 && len != 8)) {
            throw new IllegalArgumentException("Not hex color");
        }

        long hexValue = Long.parseLong(colorStr, 16);

        if (len == 6) {
            int r = (int) ((hexValue >> 16) & 0xFF);
            int g = (int) ((hexValue >> 8) & 0xFF);
            int b = (int) (hexValue & 0xFF);
            return fromRgb(r, g, b);
        } else {
            int r = (int) ((hexValue >> 24) & 0xFF);
            int g = (int) ((hexValue >> 16) & 0xFF);
            int b = (int) ((hexValue >> 8) & 0xFF);
            int a = (int) (hexValue & 0xFF);
            return fromRgba(r, g, b, a);
        }
    }

    static Rgba fromTextColor(TextColor color) {
        return fromRgb(color.getValue());
    }

    static Gradient gradient(Gradient.ColorStop... stops) {
        return new Gradient(Arrays.asList(stops));
    }

    static Gradient.ColorStop colorStop(Rgba color, float position) {
        return new Gradient.ColorStop(position, color);
    }

    record Rgba(int r, int g, int b, int a) implements Color {

        public static final Codec<Rgba> OBJECT_CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.intRange(0, 255).fieldOf("r").forGetter(Rgba::r),
                        Codec.intRange(0, 255).fieldOf("g").forGetter(Rgba::g),
                        Codec.intRange(0, 255).fieldOf("b").forGetter(Rgba::b),
                        Codec.intRange(0, 255).optionalFieldOf("a", 255).forGetter(Rgba::a)
                ).apply(instance, Rgba::new)
        );

        public static final Codec<Rgba> HEX_CODEC = Codec.STRING.flatXmap(
                s -> {
                    try {
                        return DataResult.success(Color.fromHex(s));
                    } catch (IllegalArgumentException e) {
                        return DataResult.error(e::getMessage);
                    }
                },
                rgba -> rgba.a == 255 ? DataResult.success(String.format("#%02X%02X%02X", rgba.r(), rgba.g(), rgba.b()))
                        : DataResult.success(String.format("#%02X%02X%02X%02X", rgba.r(), rgba.g(), rgba.b(), rgba.a()))
        );

        public static final Codec<Rgba> CODEC = Codec.either(OBJECT_CODEC, HEX_CODEC).xmap(
                either -> either.map(rgba -> rgba, hexRgba -> hexRgba),
                Either::left
        );

    }

    record Gradient(List<ColorStop> stops) implements Color {

        public static final Codec<Gradient> CODEC = ColorStop.CODEC.listOf()
                .xmap(Gradient::new, Gradient::stops);

        public record ColorStop(float pos, Rgba color) {

            public static final Codec<ColorStop> CODEC = RecordCodecBuilder.create(instance ->
                    instance.group(
                            Codec.FLOAT.fieldOf("position").forGetter(ColorStop::pos),
                            Rgba.CODEC.fieldOf("color").forGetter(ColorStop::color)
                    ).apply(instance, ColorStop::new)
            );

        }

        public Gradient(List<ColorStop> stops) {
            this.stops = stops.stream()
                    .filter(s -> s.pos >= 0.0f && s.pos <= 1.0f)
                    .sorted(Comparator.comparingDouble(ColorStop::pos)
                            .thenComparingDouble(s -> s.color.r() + s.color.g() + s.color.b()))
                    .collect(Collectors.toMap(
                            ColorStop::pos,
                            s -> s,
                            (existing, replacement) -> existing,
                            TreeMap::new
                    )).values().stream().toList();
        }

        public Rgba calculateRgba(float ratio) {
            if (stops.isEmpty()) return new Rgba(0, 0, 0, 255);
            float p = Mth.clamp(ratio, 0.0f, 1.0f);

            if (p <= stops.getFirst().pos)
                return stops.getFirst().color;
            if (p >= stops.getLast().pos)
                return stops.getLast().color;

            for (int i = 0; i < stops.size() - 1; i++) {
                ColorStop start = stops.get(i);
                ColorStop end = stops.get(i + 1);

                if (p >= start.pos && p <= end.pos) {
                    float t = (p - start.pos) / (end.pos - start.pos);
                    return lerp(start.color, end.color, t);
                }
            }
            return stops.getFirst().color;
        }

        private Rgba lerp(Rgba c1, Rgba c2, float t) {
            return new Rgba(
                    (int) Mth.lerp(t, c1.r(), c2.r()),
                    (int) Mth.lerp(t, c1.g(), c2.g()),
                    (int) Mth.lerp(t, c1.b(), c2.b()),
                    (int) Mth.lerp(t, c1.a(), c2.a())
            );
        }

    }

}
