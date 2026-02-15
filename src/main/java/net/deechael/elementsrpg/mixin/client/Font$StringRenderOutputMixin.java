package net.deechael.elementsrpg.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.chat.GradientColorable;
import net.deechael.elementsrpg.renderer.GradientVertexConsumerWrapper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.network.chat.Style;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.gui.Font$StringRenderOutput")
public class Font$StringRenderOutputMixin {

    @Redirect(
            method = "accept(ILnet/minecraft/network/chat/Style;I)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;renderChar(Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;ZZFFFLorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFI)V")
    )
    private void elementsrpg$accept(Font instance, BakedGlyph glyph, boolean bold, boolean italic, float boldOffset, float x, float y, Matrix4f pose, VertexConsumer buffer, float r, float g, float b, float a, int light, int pos, Style style, int codePoint) {
        Color.Gradient gradient = ((GradientColorable) style).getGradient();
        if (gradient != null) {
            instance.renderChar(glyph, bold, italic, boldOffset, x, y, pose,
                    new GradientVertexConsumerWrapper(buffer, gradient),
                    r, g, b, a, light);
            return;
        }

        instance.renderChar(glyph, bold, italic, boldOffset, x, y, pose, buffer, r, g, b, a, light);
    }

}
