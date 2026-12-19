package com.eclipsebkb.arcanamod.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/**
 * Overdraw stage 3: a pale spirit that manifests near the network and drifts around it, bobbing, until it fades.
 * Purely visual and client-side, so it can frighten but can never break blocks, take items or undo progress.
 * The spawn position is the centre it circles.
 */
public class VeilSpiritParticle extends TextureSheetParticle {
    private final double cx;
    private final double cy;
    private final double cz;
    private final double radius;
    private final float spin;
    private float angle;

    protected VeilSpiritParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z, 0, 0, 0);
        this.cx = x;
        this.cy = y;
        this.cz = z;
        this.radius = 1.5 + random.nextDouble() * 2.0;
        this.spin = (random.nextBoolean() ? 1 : -1) * (0.025f + random.nextFloat() * 0.02f);
        this.angle = random.nextFloat() * Mth.TWO_PI;
        this.gravity = 0;
        this.hasPhysics = false;
        this.lifetime = 100 + random.nextInt(60);
        this.quadSize = 0.55f + random.nextFloat() * 0.25f;
        setColor(0.82f, 0.86f, 1.0f);
        this.alpha = 0;
        pickSprite(sprites);
        place();
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
    }

    private void place() {
        setPos(cx + Math.cos(angle) * radius, cy + 0.4 * Math.sin(age * 0.08) + age * 0.004, cz + Math.sin(angle) * radius);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        angle += spin;
        place();
        float life = (float) age / lifetime;
        float fade = life < 0.15f ? life / 0.15f : life > 0.8f ? (1f - life) / 0.2f : 1f;
        alpha = fade * (0.35f + 0.15f * Mth.sin(age * 0.2f));
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double vx, double vy, double vz) {
            return new VeilSpiritParticle(level, x, y, z, sprites);
        }
    }
}
