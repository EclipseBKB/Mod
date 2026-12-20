package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's own sound events (assets/arcanamod/sounds.json), so each has a subtitle and can be swapped later. */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ArcanaMod.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> CHIME_RING = register("block.chime.ring");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHIME_RESONANCE = register("block.chime.resonance");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOURCE_HUM = register("block.celestial_array.hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> GEODE_HUM = register("block.geode_resonator.hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> VEIL_WHISPER = register("veil.whisper");
    public static final DeferredHolder<SoundEvent, SoundEvent> VEIL_SPIRIT = register("veil.spirit");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ArcanaMod.id(name)));
    }

    private ModSounds() {
    }
}
