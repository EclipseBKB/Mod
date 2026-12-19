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

    private ModParticles() {
    }
}
