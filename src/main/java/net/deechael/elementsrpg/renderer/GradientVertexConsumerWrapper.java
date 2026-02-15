package net.deechael.elementsrpg.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.deechael.elementsrpg.chat.Color;
import org.jetbrains.annotations.NotNull;

public class GradientVertexConsumerWrapper implements VertexConsumer {
    private final VertexConsumer parent;
    private Color.Gradient gradient;

    public GradientVertexConsumerWrapper(VertexConsumer parent, Color.Gradient gradient) {
        this.parent = parent;
        this.gradient = gradient;
    }

    public Color.Gradient getGradient() {
        return gradient;
    }

    @Override
    @NotNull
    public VertexConsumer addVertex(float x, float y, float z) {
        return parent.addVertex(x, y, z);
    }

    @Override
    @NotNull
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return parent.setColor(r, g, b, a);
    }

    @Override
    @NotNull
    public VertexConsumer setUv(float u, float v) {
        return parent.setUv(u, v);
    }

    @Override
    @NotNull
    public VertexConsumer setUv1(int u, int v) {
        return parent.setUv1(u, v);
    }

    @Override
    @NotNull
    public VertexConsumer setUv2(int u, int v) {
        return parent.setUv2(u, v);
    }

    @Override
    @NotNull
    public VertexConsumer setNormal(float x, float y, float z) {
        return parent.setNormal(x, y, z);
    }


    public void clearGradient() {
        this.gradient = null;
    }

}
