package net.deechael.elementsrpg.utils;

import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.chat.GradientColorable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public final class DebugUtils {

    private final static List<TextColor> RANDOM_TEXT_COLORS = List.of(
            TextColor.parseColor("#66ccff").getOrThrow(),
            TextColor.parseColor("#ff0000").getOrThrow(),
            TextColor.parseColor("#00ff00").getOrThrow(),
            TextColor.parseColor("#ff00ff").getOrThrow(),
            TextColor.parseColor("#ffffff").getOrThrow(),
            TextColor.parseColor("#000000").getOrThrow(),
            TextColor.parseColor("#aaccbb").getOrThrow(),
            TextColor.parseColor("#ddee44").getOrThrow()
    );

    private final static List<Color.Gradient> RANDOM_GRADIENTS = List.of(
            Color.gradient(
                    Color.colorStop(
                            Color.fromRgb(24, 15, 156),
                            0.0f
                    ),
                    Color.colorStop(
                            Color.fromRgb(255, 166, 1),
                            1.0f
                    )
            ),
            Color.gradient(
                    Color.colorStop(
                            Color.RED,
                            0.0f
                    ),
                    Color.colorStop(
                            Color.WHITE,
                            1.0f
                    )
            ),
            Color.gradient(
                    Color.colorStop(
                            Color.GREEN,
                            0.0f
                    ),
                    Color.colorStop(
                            Color.WHITE,
                            1.0f
                    )
            ),
            Color.gradient(
                    Color.colorStop(
                            Color.LIGHT_PURPLE,
                            0.0f
                    ),
                    Color.colorStop(
                            Color.WHITE,
                            1.0f
                    )
            )
    );

    public static Component textWithRandomColor(String text) {
        Random random = new Random();
        if (random.nextInt(10) < 5) {
            return Component.literal(text).withStyle(Style.EMPTY.withColor(RANDOM_TEXT_COLORS.get(random.nextInt(RANDOM_TEXT_COLORS.size()))));
        } else {
            return Component.literal(text).withStyle(((GradientColorable) Style.EMPTY).withGradient(RANDOM_GRADIENTS.get(random.nextInt(RANDOM_GRADIENTS.size()))));
        }
    }

    public static Component textWithRandomGraident(String text) {
        Random random = new Random();
        return Component.literal(text).withStyle(((GradientColorable) Style.EMPTY).withGradient(RANDOM_GRADIENTS.get(random.nextInt(RANDOM_GRADIENTS.size()))));
    }

    private DebugUtils() {}

}
