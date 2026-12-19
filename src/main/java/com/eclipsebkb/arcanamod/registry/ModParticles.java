package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ArcanaMod.MOD_ID);

    /** Pale silver mote that travels along conduits. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MOTE =
            PARTICLES.register("mote", () -> new SimpleParticleType(false));

    /** Overdraw stage 2: a dark shape at the edge of vision that is gone when you look at it. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SHADE =
            PARTICLES.register("shade", () -> new SimpleParticleType(true));
    /** Overdraw stage 3: a pale spirit drifting around the network. Client-side only; it touches nothing. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> VEIL_SPIRIT =
            PARTICLES.register("veil_spirit", () -> new SimpleParticleType(true));

    private ModParticles() {
    }
}
