package com.eclipsebkb.arcanamod.arcana;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OverdrawTrackerTest {
    @Test
    void stageStartsOnlyAfterTwoSeconds() {
        OverdrawTracker t = new OverdrawTracker();
        for (int i = 0; i < OverdrawTracker.DEBOUNCE_TICKS - 1; i++) assertEquals(0, t.update(1.1, 1));
        assertEquals(1, t.update(1.1, 1));
    }

    @Test
    void briefSpikeIsIgnored() {
        OverdrawTracker t = new OverdrawTracker();
        for (int i = 0; i < 30; i++) t.update(1.1, 1);
        t.update(0.9, 1);
        for (int i = 0; i < 30; i++) assertEquals(0, t.update(1.1, 1));
    }

    @Test
    void stageEndsOnlyWhenClearlyBelowForTwoSeconds() {
        OverdrawTracker t = new OverdrawTracker();
        t.update(1.1, 40);
        assertEquals(1, t.stage());
        // Just under the line but inside the hysteresis band: stays overdrawn.
        assertEquals(1, t.update(0.98, 100));
        assertEquals(1, t.update(0.9, 39));
        assertEquals(0, t.update(0.9, 1));
    }

    @Test
    void escalatesAcrossStages() {
        OverdrawTracker t = new OverdrawTracker();
        assertEquals(3, t.update(2.0, 40));
        assertEquals(3, t.update(1.3, 39));
        assertEquals(2, t.update(1.3, 1));
    }
}
