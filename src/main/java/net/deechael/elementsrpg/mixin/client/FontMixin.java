package net.deechael.elementsrpg.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.deechael.elementsrpg.chat.Color;
import net.deechael.elementsrpg.renderer.GradientVertexConsumerWrapper;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Font.class)
public class FontMixin {

    @Inject(
            method = "renderChar(Lnet/minecraft/client/gui/font/glyphs/BakedGlyph;ZZFFFLorg/joml/Matrix4f;Lcom/mojang/blaze3d/vertex/VertexConsumer;FFFFI)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void elementsrpg$renderChar(BakedGlyph glyph, boolean bold, boolean italic, float boldOffset, float x, float y,
                                        Matrix4f pose, VertexConsumer buffer, float r, float g, float b, float a, int packedLight, CallbackInfo ci) {
        if (buffer instanceof GradientVertexConsumerWrapper colorable) {
            Color.Gradient gradient = colorable.getGradient();

            if (gradient != null) {
                ci.cancel();

                Color.Rgba top = gradient.calculateRgba(0.0f);
                Color.Rgba bot = gradient.calculateRgba(1.0f);

                elementsrpg$renderGradientGlyph(glyph, italic, x, y, pose, buffer, top, bot, r, g, b, a, packedLight);

                if (bold) {
                    elementsrpg$renderGradientGlyph(glyph, italic, x + boldOffset, y, pose, buffer, top, bot, r, g, b, a, packedLight);
                }
            }

            colorable.clearGradient();
        }
    }

    @Unique
    private void elementsrpg$renderGradientGlyph(BakedGlyph glyph, boolean italic, float x, float y, Matrix4f pose,
                                                 VertexConsumer buffer, Color.Rgba top, Color.Rgba bot,
                                                 float rFact, float gFact, float bFact, float alpha, int light) {
        float x1 = x + glyph.left;
        float x2 = x + glyph.right;
        float y1 = y + glyph.up;
        float y2 = y + glyph.down;
        float skew = italic ? 1.0f + 0.25f : 0.0f;

        elementsrpg$vertex(buffer, pose, x1 + skew, y1, top, rFact, gFact, bFact, alpha, glyph.u0, glyph.v0, light);
        elementsrpg$vertex(buffer, pose, x1 - skew, y2, bot, rFact, gFact, bFact, alpha, glyph.u0, glyph.v1, light);
        elementsrpg$vertex(buffer, pose, x2 - skew, y2, bot, rFact, gFact, bFact, alpha, glyph.u1, glyph.v1, light);
        elementsrpg$vertex(buffer, pose, x2 + skew, y1, top, rFact, gFact, bFact, alpha, glyph.u1, glyph.v0, light);
    }

    // FIXME: 我想实现多段渐变，但是这个代码有问题，还需要修复
    @Unique
    private void elementsrpg$renderGradientGlyph(BakedGlyph glyph, boolean italic, float x, float y, Matrix4f pose,
                                                 VertexConsumer buffer, Color.Gradient gradient,
                                                 float rFact, float gFact, float bFact, float alpha, int light) {
        List<Color.Gradient.ColorStop> stops = gradient.stops();
        if (stops.isEmpty())
            return;

        float xLeft = x + glyph.left;
        float xRight = x + glyph.right;
        float yTop = y + glyph.up;
        float yBottom = y + glyph.down;
        float height = yBottom - yTop;
        float skew = italic ? 0.25f : 0.0f;

        if (stops.getFirst().pos() > 0.0f) {
            float segEnd = yTop + (stops.getFirst().pos() * height);
            Color.Rgba c = stops.getFirst().color();
            elementsrpg$drawRectSegment(buffer, pose, xLeft, xRight, yTop, segEnd, c, c, glyph, rFact, gFact, bFact, alpha, light, skew, yTop, yBottom);
        }

        for (int i = 0; i < stops.size() - 1; i++) {
            Color.Gradient.ColorStop start = stops.get(i);
            Color.Gradient.ColorStop end = stops.get(i + 1);

            float segmentYStart = yTop + (start.pos() * height);
            float segmentYEnd = yTop + (end.pos() * height);

            elementsrpg$drawRectSegment(
                    buffer, pose,
                    xLeft, xRight,
                    segmentYStart, segmentYEnd,
                    start.color(), end.color(),
                    glyph, rFact, gFact, bFact, alpha, light, skew,
                    yTop, yBottom
            );
        }

        if (stops.getLast().pos() < 1.0f) {
            float segStart = yTop + (stops.getLast().pos() * height);
            Color.Rgba c = stops.getLast().color();
            elementsrpg$drawRectSegment(buffer, pose, xLeft, xRight, segStart, yBottom, c, c, glyph, rFact, gFact, bFact, alpha, light, skew, yTop, yBottom);
        }
    }

    @Unique
    private void elementsrpg$drawRectSegment(VertexConsumer buffer, Matrix4f pose,
                                             float xL, float xR, float yS, float yE,
                                             Color.Rgba c1, Color.Rgba c2,
                                             BakedGlyph glyph, float rf, float gf, float bf, float alpha, int light,
                                             float skew, float totalYTop, float totalYBottom) {

        float totalHeight = totalYBottom - totalYTop;
        float vS = Mth.lerp((yS - totalYTop) / totalHeight, glyph.v0, glyph.v1);
        float vE = Mth.lerp((yE - totalYTop) / totalHeight, glyph.v0, glyph.v1);

        float skewS = (totalYBottom - yS) * skew;
        float skewE = (totalYBottom - yE) * skew;

        elementsrpg$vertex(buffer, pose, xL + skewS, yS, c1, rf, gf, bf, alpha, glyph.u0, vS, light);
        elementsrpg$vertex(buffer, pose, xL + skewE, yE, c2, rf, gf, bf, alpha, glyph.u0, vE, light);
        elementsrpg$vertex(buffer, pose, xR + skewS, yS, c1, rf, gf, bf, alpha, glyph.u1, vS, light);
    }

    @Unique
    private void elementsrpg$vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, Color.Rgba color,
                                    float rf, float gf, float bf, float alpha, float u, float v, int light) {
        buffer.addVertex(pose, x, y, 0.0f)
                .setColor(
                        (color.r() / 255.0f) * rf,
                        (color.g() / 255.0f) * gf,
                        (color.b() / 255.0f) * bf,
                        (color.a() / 255.0f) * alpha
                )
                .setUv(u, v)
                .setLight(light);
    }

}
