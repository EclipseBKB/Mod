package com.eclipsebkb.arcanamod.arcana;

import net.minecraft.util.StringRepresentable;

/**
 * The five chime pitches (design doc v2, "Chimes"): low C, low-middle G, middle C, high-middle G and high C.
 * Frequencies are relative to middle C, so every pairing is an octave, a fifth or a fourth (or one of those
 * plus an octave) and they all harmonise. The range 0.5 to 2.0 is also exactly Minecraft's sound pitch range.
 *
 * <p>Only the three middle pitches are known at first; the low and high pitches are discovered later.
 */
public enum Pitch implements StringRepresentable {
    LOW_C("low_c", 0.5f, 'C', false),
    LOW_G("low_g", 0.75f, 'G', true),
    MIDDLE_C("middle_c", 1.0f, 'C', true),
    HIGH_G("high_g", 1.5f, 'G', true),
    HIGH_C("high_c", 2.0f, 'C', false);

    private static final Pitch[] VALUES = values();
    private static final Pitch[] MIDDLE = {LOW_G, MIDDLE_C, HIGH_G};

    private final String name;
    private final float frequency;
    private final char note;
    private final boolean knownAtFirst;

    Pitch(String name, float frequency, char note, boolean knownAtFirst) {
        this.name = name;
        this.frequency = frequency;
        this.note = note;
        this.knownAtFirst = knownAtFirst;
    }

    /** Frequency relative to middle C, also used directly as the sound pitch. */
    public float frequency() {
        return frequency;
    }

    public boolean knownAtFirst() {
        return knownAtFirst;
    }

    /** True for the same note letter in another octave, such as middle C and high C. */
    public boolean sameNoteAs(Pitch other) {
        return note == other.note;
    }

    /**
     * Gear ratio: the intensity multiplier when a chime at this pitch drives a neighbour at {@code driven}.
     * Driving one an octave higher doubles intensity (and so the load a device adds); an octave lower halves it.
     */
    public double ratioTo(Pitch driven) {
        return (double) driven.frequency / frequency;
    }

    /** The next pitch up (wrapping) that passes {@code known}, or this pitch if none does. */
    public Pitch next(java.util.function.Predicate<Pitch> known, boolean down) {
        for (int i = 1; i <= VALUES.length; i++) {
            int step = down ? -i : i;
            Pitch p = VALUES[Math.floorMod(ordinal() + step, VALUES.length)];
            if (known.test(p)) return p;
        }
        return this;
    }

    /**
     * A source's favoured note for this world. Early sources always favour one of the three middle notes, so no
     * early build depends on a pitch the player has not found. Seeded so it differs between worlds.
     */
    public static Pitch favoured(long worldSeed, long sourceSalt) {
        long h = worldSeed ^ (sourceSalt * 0x9E3779B97F4A7C15L);
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        return MIDDLE[(int) Math.floorMod(h, 3L)];
    }

    public static Pitch byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : MIDDLE_C;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
