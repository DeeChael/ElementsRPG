package net.deechael.elementsrpg.mixin;

import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.chat.GradientColorable;
import net.deechael.elementsrpg.utils.ObjectUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

@Mixin(Style.class)
@Implements(@Interface(iface = GradientColorable.class, prefix = "elementsrpg$gradient_colorable$"))
public abstract class StyleMixin {

    @Shadow
    private static <T> Style checkEmptyAfterChange(Style style, @Nullable T oldValue, @Nullable T newValue) {
        return null;
    }

    @Unique
    @Nullable
    private Color.Gradient elementsrpg$gradient_colorable$gradient = null;

    @Nullable
    public Color.Gradient elementsrpg$gradient_colorable$getGradient() {
        if (this.elementsrpg$gradient_colorable$gradient != null) {
            System.out.println("Getting gradient: " + this.elementsrpg$gradient_colorable$gradient);
        }
        return elementsrpg$gradient_colorable$gradient;
    }

    public Style elementsrpg$gradient_colorable$withGradient(Color.Gradient gradient) {
        return Objects.equals(this.elementsrpg$gradient_colorable$gradient, gradient)
                ? (Style) (Object) this
                : checkEmptyAfterChange(
                StyleMixin.elementsrpg$create(
                        ((Style) (Object) this).color,
                        ((Style) (Object) this).bold,
                        ((Style) (Object) this).italic,
                        ((Style) (Object) this).underlined,
                        ((Style) (Object) this).strikethrough,
                        ((Style) (Object) this).obfuscated,
                        ((Style) (Object) this).clickEvent,
                        ((Style) (Object) this).hoverEvent,
                        ((Style) (Object) this).insertion,
                        ((Style) (Object) this).font,
                        gradient
                ),
                this.elementsrpg$gradient_colorable$gradient,
                gradient
        );
    }

    public void elementsrpg$gradient_colorable$setGradient(Color.Gradient gradient) {
        this.elementsrpg$gradient_colorable$gradient = gradient;
    }

    @ModifyArg(
            method = {
                    "withColor(Lnet/minecraft/network/chat/TextColor;)Lnet/minecraft/network/chat/Style;", "withBold", "withItalic", "withUnderlined",
                    "withStrikethrough", "withObfuscated", "withClickEvent",
                    "withHoverEvent", "withInsertion", "withFont"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Style;checkEmptyAfterChange(Lnet/minecraft/network/chat/Style;Ljava/lang/Object;Ljava/lang/Object;)Lnet/minecraft/network/chat/Style;"
            ),
            index = 0
    )
    private Style elementsrpg$checkEmptyAfterChange(Style style) {
        ((StyleMixin) (Object) style).elementsrpg$gradient_colorable$gradient = this.elementsrpg$gradient_colorable$gradient;
        return style;
    }

    @Inject(method = {"applyFormat", "applyLegacyFormat", "applyFormats"}, at = @At("RETURN"))
    private void elementsrpg$onStyleChanged(CallbackInfoReturnable<Style> cir) {
        if (this.elementsrpg$gradient_colorable$gradient == null)
            return;
        Style result = cir.getReturnValue();
        if (result == Style.EMPTY)
            return;
        ((StyleMixin) (Object) result).elementsrpg$gradient_colorable$gradient = this.elementsrpg$gradient_colorable$gradient;
    }

    @Inject(method = "applyTo", at = @At("RETURN"), cancellable = true)
    public void elementsrpg$applyTo(Style style, CallbackInfoReturnable<Style> cir) {
        if (this.elementsrpg$gradient_colorable$gradient == null)
            return;
        Style result = cir.getReturnValue();
        if (result == Style.EMPTY) {
            result = new Style(
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );
            cir.setReturnValue(result);
        }
        Color.Gradient thisGradient = ((GradientColorable) this).getGradient();
        Color.Gradient anotherGradient = ((GradientColorable) style).getGradient();
        ((StyleMixin) (Object) result).elementsrpg$gradient_colorable$gradient = thisGradient != null ? thisGradient : anotherGradient;
    }

    @Inject(method = "equals", at = @At("HEAD"), cancellable = true)
    public void elementsrpg$equals(Object other, CallbackInfoReturnable<Boolean> cir) {
        if (this == other) {
            cir.setReturnValue(true);
            return;
        }
        if (!(other instanceof Style anotherStyle)) {
            cir.setReturnValue(false);
            return;
        }

        Style thisStyle = (Style) (Object) this;
        boolean originalEquals =
                Objects.equals(thisStyle.color, anotherStyle.color) &&
                        Objects.equals(thisStyle.bold, anotherStyle.bold) &&
                        Objects.equals(thisStyle.italic, anotherStyle.italic) &&
                        Objects.equals(thisStyle.underlined, anotherStyle.underlined) &&
                        Objects.equals(thisStyle.strikethrough, anotherStyle.strikethrough) &&
                        Objects.equals(thisStyle.obfuscated, anotherStyle.obfuscated) &&
                        Objects.equals(thisStyle.clickEvent, anotherStyle.clickEvent) &&
                        Objects.equals(thisStyle.hoverEvent, anotherStyle.hoverEvent) &&
                        Objects.equals(thisStyle.insertion, anotherStyle.insertion) &&
                        Objects.equals(thisStyle.font, anotherStyle.font);

        if (!originalEquals) {
            cir.setReturnValue(false);
        } else {
            cir.setReturnValue(Objects.equals(this.elementsrpg$gradient_colorable$gradient, ((GradientColorable) anotherStyle).getGradient()));
        }
    }

    @Unique
    private static Style elementsrpg$create(
            TextColor color,
            Boolean bold,
            Boolean italic,
            Boolean underlined,
            Boolean strikethrough,
            Boolean obfuscated,
            ClickEvent clickEvent,
            HoverEvent hoverEvent,
            String insertion,
            ResourceLocation font,
            Color.Gradient gradient
    ) {

        if (ObjectUtils.allNull(
                color,
                bold,
                italic,
                underlined,
                strikethrough,
                obfuscated,
                clickEvent,
                hoverEvent,
                insertion,
                font,
                gradient
        ))
            return Style.EMPTY;
        Style style = new Style(
                color,
                bold,
                italic,
                underlined,
                strikethrough,
                obfuscated,
                clickEvent,
                hoverEvent,
                insertion,
                font
        );
        ((StyleMixin) (Object) style).elementsrpg$gradient_colorable$gradient = gradient;
        return style;
    }

}
