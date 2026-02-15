package net.deechael.elementsrpg.renderer;

import net.deechael.elementsrpg.particle.ComponentParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

public class DamageNumberRenderer {

    private final static Deque<ComponentParticle> particles = new ArrayDeque<>();

    public static void showDamage(LivingEntity entity, Component text, float scale) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null)
            return;

        ClientLevel world = client.level;

        if (world == null || world != entity.level()) {
            return;
        }

        if (entity.distanceToSqr(client.player) > 2304) {
            return;
        }

        int particleLimit;
        ParticleStatus status = client.options.particles().get();
        particleLimit = switch (status) {
            case ALL -> 256;
            case DECREASED -> 64;
            case MINIMAL -> 16;
        };

        while (DamageNumberRenderer.particles.size() >= particleLimit) {
            ComponentParticle particle = DamageNumberRenderer.particles.poll();
            if (particle != null) {
                particle.remove();
            }
        }

        Vec3 centralPos = entity.position().add(0.0F, entity.getBbHeight() + 0.25F, 0.0F);

        double radius = Math.min(
                entity.getBoundingBox().getXsize(),
                Math.min(
                        entity.getBoundingBox().getYsize(),
                        entity.getBoundingBox().getZsize()
                )
        ) / 2;

        Random random = new Random();

        Vec3 pos = centralPos.add(
                random.nextDouble() * (radius * 2) - radius,
                random.nextDouble() * (radius * 2) - radius,
                random.nextDouble() * (radius * 2) - radius
        );

        ComponentParticle particle = new ComponentParticle(world, pos.x, pos.y, pos.z);

        particle.component = text;
        particle.scale = scale;

        DamageNumberRenderer.particles.add(particle);
        client.particleEngine.add(particle);
    }

    private DamageNumberRenderer() {
    }

}
