package com.eclipsebkb.arcanamod.arcana;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArcanaMathTest {
    @Test
    void stagesFollowThresholds() {
        assertEquals(0, ArcanaMath.rawStage(0.5));
        assertEquals(0, ArcanaMath.rawStage(1.0));
        assertEquals(1, ArcanaMath.rawStage(1.1));
        assertEquals(2, ArcanaMath.rawStage(1.3));
        assertEquals(3, ArcanaMath.rawStage(1.6));
        assertEquals(3, ArcanaMath.rawStage(Double.POSITIVE_INFINITY));
    }

    @Test
    void stageOneSlowsDevicesByRatio() {
        assertEquals(1.0, ArcanaMath.speedMultiplier(0, 0.9));
        assertEquals(1.0 / 1.2, ArcanaMath.speedMultiplier(1, 1.2), 1e-9);
        assertEquals(0.0, ArcanaMath.speedMultiplier(3, 2.0));
    }

    @Test
    void statesReadCorrectly() {
        assertEquals(NetworkState.DORMANT, ArcanaMath.state(false, 64, 16, 0));
        assertEquals(NetworkState.DORMANT, ArcanaMath.state(true, 0, 0, 0));
        assertEquals(NetworkState.IDLE, ArcanaMath.state(true, 64, 0, 0));
        assertEquals(NetworkState.WORKING, ArcanaMath.state(true, 64, 32, 0));
        assertEquals(NetworkState.NEAR_CAPACITY, ArcanaMath.state(true, 64, 60, 0));
        assertEquals(NetworkState.OVERDRAWN, ArcanaMath.state(true, 64, 80, 1));
    }

    @Test
    void oneArrayRunsFourAlembicsByDay() {
        double capacity = ArcanaMath.celestialOutput(6000, 1.0f, false, false);
        assertEquals(64, capacity);
        assertEquals(0, ArcanaMath.rawStage(ArcanaMath.ratio(4 * 16, capacity)));
        assertEquals(1, ArcanaMath.rawStage(ArcanaMath.ratio(5 * 16, capacity)));
    }

    @Test
    void nightOutputFollowsMoon() {
        assertEquals(96, ArcanaMath.celestialOutput(18000, 1.0f, false, false));
        assertEquals(32, ArcanaMath.celestialOutput(18000, 0.0f, false, false));
        assertEquals(48, ArcanaMath.celestialOutput(18000, 1.0f, false, true));
    }

    @Test
    void duskDipsBelowBothSides() {
        double mid = ArcanaMath.celestialOutput(12000, 1.0f, false, false);
        assertTrue(mid < 64, "dusk should dip below daytime output");
        assertEquals(40, mid, 1e-9); // halfway between 64 and 96 is 80, halved by the dip
    }

    @Test
    void wheelSpinFollowsLoad() {
        assertEquals(0, ArcanaMath.wheelSpin(NetworkState.DORMANT, 64, 0, 1));
        double idle = ArcanaMath.wheelSpin(NetworkState.IDLE, 64, 0, 1);
        double busy = ArcanaMath.wheelSpin(NetworkState.WORKING, 64, 48, 1);
        assertTrue(busy > idle);
    }

    @Test
    void geodeResonatorMustBeUndergroundAndGrowsWithDepth() {
        assertEquals(0, ArcanaMath.geodeOutput(30, true), "open sky gives nothing");
        assertEquals(0, ArcanaMath.geodeOutput(64, false), "at the surface gives nothing even roofed");
        assertEquals(16, ArcanaMath.geodeOutput(63, false), 1e-9);
        assertEquals(16 + 0.4 * 63, ArcanaMath.geodeOutput(0, false), 1e-9);
        assertEquals(64, ArcanaMath.geodeOutput(-57, false), 1e-9);
        assertEquals(64, ArcanaMath.geodeOutput(-64, false), 1e-9);
        assertTrue(ArcanaMath.geodeOutput(-20, false) > ArcanaMath.geodeOutput(20, false));
    }

    @Test
    void earthCurrentMustCoverEarthDevices() {
        assertFalse(ArcanaMath.earthCurrentSuffices(0, 0), "no resonator, no earth current");
        assertTrue(ArcanaMath.earthCurrentSuffices(40, 0));
        assertTrue(ArcanaMath.earthCurrentSuffices(40, 40));
        assertFalse(ArcanaMath.earthCurrentSuffices(40, 41));
    }

    @Test
    void moonlightWorksOnlyAtNightAndFasterAtFullMoon() {
        assertEquals(0, ArcanaMath.moonlightRate(6000, 1f, false), "not by day");
        assertEquals(0, ArcanaMath.moonlightRate(18000, 1f, true), "not in rain");
        assertEquals(1.0, ArcanaMath.moonlightRate(18000, 1f, false), 1e-9);
        assertEquals(0.25, ArcanaMath.moonlightRate(18000, 0f, false), 1e-9);
        assertTrue(ArcanaMath.moonUp(13000) && !ArcanaMath.moonUp(23000) && ArcanaMath.moonUp(24000 * 3 + 20000));
    }
}
