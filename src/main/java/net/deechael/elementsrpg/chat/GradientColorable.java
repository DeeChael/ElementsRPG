package net.deechael.elementsrpg.chat;

import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;

public interface GradientColorable {

    @Nullable
    Color.Gradient getGradient();

    Style withGradient(@Nullable Color.Gradient gradient);

    void setGradient(@Nullable Color.Gradient gradient);

}
