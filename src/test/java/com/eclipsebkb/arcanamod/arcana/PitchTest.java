package com.eclipsebkb.arcanamod.arcana;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PitchTest {
    @Test
    void everyPairingIsConsonant() {
        // Octave (2:1), fifth (3:2), fourth (4:3), and the same plus an octave (3:1, 8:3).
        Set<Double> consonant = Set.of(2.0, 1.5, 4.0 / 3.0, 3.0, 8.0 / 3.0, 4.0);
        for (Pitch a : Pitch.values()) {
            for (Pitch b : Pitch.values()) {
                if (a.ordinal() >= b.ordinal()) continue;
                double r = a.ratioTo(b);
                assertTrue(consonant.stream().anyMatch(c -> Math.abs(c - r) < 1e-9), a + " to " + b + " = " + r);
            }
        }
    }

    @Test
    void octaveUpDoublesAndDownHalves() {
        assertEquals(2.0, Pitch.MIDDLE_C.ratioTo(Pitch.HIGH_C), 1e-9);
        assertEquals(0.5, Pitch.MIDDLE_C.ratioTo(Pitch.LOW_C), 1e-9);
        assertEquals(1.5, Pitch.MIDDLE_C.ratioTo(Pitch.HIGH_G), 1e-9);
    }

    @Test
    void soundPitchesFitMinecraftsRange() {
        for (Pitch p : Pitch.values()) assertTrue(p.frequency() >= 0.5f && p.frequency() <= 2.0f);
    }

    @Test
    void onlyTheMiddleThreeAreKnownAtFirst() {
        assertFalse(Pitch.LOW_C.knownAtFirst());
        assertTrue(Pitch.LOW_G.knownAtFirst());
        assertTrue(Pitch.MIDDLE_C.knownAtFirst());
        assertTrue(Pitch.HIGH_G.knownAtFirst());
        assertFalse(Pitch.HIGH_C.knownAtFirst());
    }

    @Test
    void tuningSkipsUnknownPitchesAndWraps() {
        assertEquals(Pitch.MIDDLE_C, Pitch.LOW_G.next(Pitch::knownAtFirst, false));
        assertEquals(Pitch.LOW_G, Pitch.HIGH_G.next(Pitch::knownAtFirst, false));
        assertEquals(Pitch.HIGH_G, Pitch.LOW_G.next(Pitch::knownAtFirst, true));
        assertEquals(Pitch.HIGH_C, Pitch.HIGH_G.next(p -> true, false));
    }

    @Test
    void favouredNoteIsAlwaysAMiddleNoteAndVariesBySeed() {
        Set<Pitch> seen = new java.util.HashSet<>();
        for (long seed = 0; seed < 200; seed++) {
            Pitch p = Pitch.favoured(seed * 7919L, 1);
            assertTrue(p.knownAtFirst(), "early sources favour a middle note");
            assertEquals(p, Pitch.favoured(seed * 7919L, 1), "same seed, same note");
            seen.add(p);
        }
        assertEquals(3, seen.size(), "every middle note turns up across worlds");
    }

    @Test
    void chimeEfficiencyFavoursTheSourcesNote() {
        assertEquals(1.0, ArcanaMath.chimeEfficiency(Pitch.MIDDLE_C, Pitch.MIDDLE_C));
        assertEquals(0.75, ArcanaMath.chimeEfficiency(Pitch.MIDDLE_C, Pitch.HIGH_C));
        assertEquals(0.5, ArcanaMath.chimeEfficiency(Pitch.MIDDLE_C, Pitch.HIGH_G));
    }

    @Test
    void strainSagsFlatAndHealthIsInTune() {
        assertEquals(1.0f, ArcanaMath.detune(NetworkState.WORKING, 0));
        float near = ArcanaMath.detune(NetworkState.NEAR_CAPACITY, 0);
        float s1 = ArcanaMath.detune(NetworkState.OVERDRAWN, 1);
        float s3 = ArcanaMath.detune(NetworkState.OVERDRAWN, 3);
        assertTrue(near < 1f && s1 < near && s3 < s1);
    }

    @Test
    void highChimesSwingFasterAndLoadSwingsWider() {
        assertTrue(ArcanaMath.chimeSwingPeriod(Pitch.HIGH_C) < ArcanaMath.chimeSwingPeriod(Pitch.LOW_C));
        assertTrue(ArcanaMath.chimeSwingAmplitude(NetworkState.NEAR_CAPACITY, 0.9)
                > ArcanaMath.chimeSwingAmplitude(NetworkState.WORKING, 0.2));
        assertEquals(0f, ArcanaMath.chimeSwingAmplitude(NetworkState.DORMANT, 0));
    }
}
