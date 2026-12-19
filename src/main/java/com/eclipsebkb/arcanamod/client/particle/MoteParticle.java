package com.eclipsebkb.arcanamod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

/** A small pale-silver spark that glides along a conduit and fades. */
public class MoteParticle extends TextureSheetParticle {
    protected MoteParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;
        this.gravity = 0;
        this.friction = 1.0f;
        this.hasPhysics = false;
        this.lifetime = 22 + random.nextInt(6);
        this.quadSize = 0.035f + random.nextFloat() * 0.02f;
        float tint = 0.85f + random.nextFloat() * 0.15f;
        setColor(tint, tint, Math.min(1f, tint + 0.08f));
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float life = (float) age / lifetime;
        alpha = life < 0.2f ? life / 0.2f : 1f - (life - 0.2f) / 0.8f;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0; // full bright
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new MoteParticle(level, x, y, z, vx, vy, vz, sprites);
        }
    }
}
