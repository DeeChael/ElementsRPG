package net.deechael.elementsrpg.mixin;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.chat.GradientColorable;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;
import java.util.function.Function;

@Mixin(Style.Serializer.class)
public class Style$SerializerMixin {

    @Redirect(
            method = "<clinit>",
            at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/codecs/RecordCodecBuilder;mapCodec(Ljava/util/function/Function;)Lcom/mojang/serialization/MapCodec;")
    )
    private static MapCodec<Style> elementsrpg$MAP_CODEC(Function<RecordCodecBuilder.Instance<Style>, App<RecordCodecBuilder.Mu<Style>, Style>> original) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                TextColor.CODEC.optionalFieldOf("color").forGetter(style -> Optional.ofNullable(style.color)),
                Codec.BOOL.optionalFieldOf("bold").forGetter(style -> Optional.ofNullable(style.bold)),
                Codec.BOOL.optionalFieldOf("italic").forGetter(style -> Optional.ofNullable(style.italic)),
                Codec.BOOL.optionalFieldOf("underlined").forGetter(style -> Optional.ofNullable(style.underlined)),
                Codec.BOOL.optionalFieldOf("strikethrough").forGetter(style -> Optional.ofNullable(style.strikethrough)),
                Codec.BOOL.optionalFieldOf("obfuscated").forGetter(style -> Optional.ofNullable(style.obfuscated)),
                ClickEvent.CODEC.optionalFieldOf("clickEvent").forGetter(style -> Optional.ofNullable(style.clickEvent)),
                HoverEvent.CODEC.optionalFieldOf("hoverEvent").forGetter(style -> Optional.ofNullable(style.hoverEvent)),
                Codec.STRING.optionalFieldOf("insertion").forGetter(style -> Optional.ofNullable(style.insertion)),
                ResourceLocation.CODEC.optionalFieldOf("font").forGetter(style -> Optional.ofNullable(style.font)),
                Color.Gradient.CODEC.optionalFieldOf("gradient").forGetter(style -> Optional.ofNullable(((GradientColorable) style).getGradient()))
        ).apply(instance, (color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font, gradient) -> {
            Style style = new Style(
                    color.orElse(null),
                    bold.orElse(null),
                    italic.orElse(null),
                    underlined.orElse(null),
                    strikethrough.orElse(null),
                    obfuscated.orElse(null),
                    clickEvent.orElse(null),
                    hoverEvent.orElse(null),
                    insertion.orElse(null),
                    font.orElse(null)
            );
            if (gradient.isPresent()) {
                System.out.println("Deserialized gradient: " + gradient.get());
                gradient.ifPresent(g -> ((GradientColorable) style).setGradient(g));
            }
            return style;
        }));
    }

}
