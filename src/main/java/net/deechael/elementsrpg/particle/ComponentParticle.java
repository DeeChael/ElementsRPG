package net.deechael.elementsrpg.particle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class ComponentParticle extends TextureSheetParticle {

    private static final ParticleGroup GROUP = new ParticleGroup(1000);

    public Component component = Component.empty();
    public float scale = 1;

    public ComponentParticle(ClientLevel world, double x, double y, double z) {
        super(world, x, y, z);
        this.xd = 0.0D;
        this.yd = 0.2D;
        this.zd = 0.0D;
        this.friction = 0.0F;
        this.gravity = 0.0F;
        this.lifetime = 32;
    }

    @Override
    public void render(@NotNull VertexConsumer buffer, Camera camera, float tickDelta) {
        Vec3 cameraPos = camera.getPosition();

        float particleX = (float) (this.xo + (this.x - this.xo) * (double) tickDelta - cameraPos.x());
        float particleY = (float) (this.yo + (this.y - this.yo) * (double) tickDelta - cameraPos.y());
        float particleZ = (float) (this.zo + (this.z - this.zo) * (double) tickDelta - cameraPos.z());

        PoseStack poseStack = new PoseStack();
        poseStack.translate(particleX, particleY, particleZ);

        poseStack.mulPose(camera.rotation());
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0F));

        float baseScale = -0.025F * this.scale;
        poseStack.scale(baseScale, baseScale, baseScale);

        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;

        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();

        float textX = (float) font.width(this.component) / -2.0F;
        float textY = 0.0F;

        font.drawInBatch(
                this.component,
                textX,
                textY,
                16777215,
                true,
                poseStack.last().pose(),
                bufferSource,
                Font.DisplayMode.NORMAL,
                16777215,
                15728880
        );

        bufferSource.endBatch();
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.CUSTOM;
    }

    @Override
    public @NotNull Optional<ParticleGroup> getParticleGroup() {
        return Optional.of(GROUP);
    }

}