package com.eclipsebkb.arcanamod.client.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Overdraw stage 2: a ghostly shape at the edge of vision. It fades in off to the side and is gone the moment the
 * player looks straight at it. Client-side only.
 */
public class ShadeParticle extends TextureSheetParticle {
    private static final float MAX_ALPHA = 0.5f;
    private static final double LOOK_COS = Math.cos(Math.toRadians(32));
    private boolean seen;

    protected ShadeParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.gravity = 0;
        this.hasPhysics = false;
        this.lifetime = 40 + random.nextInt(30);
        this.quadSize = 0.8f + random.nextFloat() * 0.4f;
        this.xd = (random.nextDouble() - 0.5) * 0.01;
        this.yd = 0.002;
        this.zd = (random.nextDouble() - 0.5) * 0.01;
        setColor(0.06f, 0.05f, 0.09f);
        this.alpha = 0;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 eye = camera.getPosition();
        Vector3f look = camera.getLookVector();
        Vec3 to = new Vec3(x - eye.x, y - eye.y, z - eye.z).normalize();
        if (to.x * look.x() + to.y * look.y() + to.z * look.z() > LOOK_COS) seen = true;
        if (seen) {
            alpha -= 0.2f;
            if (alpha <= 0) remove();
            return;
        }
        float life = (float) age / lifetime;
        alpha = MAX_ALPHA * (life < 0.3f ? life / 0.3f : 1f - (life - 0.3f) / 0.7f);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new ShadeParticle(level, x, y, z, sprites);
        }
    }
}
