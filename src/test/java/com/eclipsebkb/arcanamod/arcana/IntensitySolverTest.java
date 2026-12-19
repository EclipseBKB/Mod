package com.eclipsebkb.arcanamod.arcana;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IntensitySolverTest {
    /** A straight line of parts, each linked to the next. */
    private static int[][] line(int n) {
        int[][] adj = new int[n][];
        for (int i = 0; i < n; i++) {
            if (i == 0) adj[i] = n > 1 ? new int[]{1} : new int[0];
            else if (i == n - 1) adj[i] = new int[]{i - 1};
            else adj[i] = new int[]{i - 1, i + 1};
        }
        return adj;
    }

    private static boolean[] sources(int n, int... idx) {
        boolean[] s = new boolean[n];
        for (int i : idx) s[i] = true;
        return s;
    }

    @Test
    void conduitsPassIntensityUnchanged() {
        var r = IntensitySolver.solve(new Pitch[]{null, null, null}, sources(3, 0), line(3));
        assertArrayEquals(new double[]{1, 1, 1}, r.intensity(), 1e-9);
        assertArrayEquals(new int[]{0, 1, 2}, r.depth());
        assertFalse(r.discordant());
    }

    @Test
    void chimeDrivingAnOctaveUpDoublesIntensity() {
        // source, middle C, high C, conduit, device
        Pitch[] p = {null, Pitch.MIDDLE_C, Pitch.HIGH_C, null, null};
        var r = IntensitySolver.solve(p, sources(5, 0), line(5));
        assertEquals(1.0, r.intensity()[1], 1e-9);
        assertEquals(2.0, r.intensity()[2], 1e-9);
        assertEquals(2.0, r.intensity()[4], 1e-9);
        assertFalse(r.discordant());
    }

    @Test
    void chainsCompoundAndStepBackDown() {
        Pitch[] p = {null, Pitch.LOW_G, Pitch.HIGH_G, Pitch.MIDDLE_C, null};
        var r = IntensitySolver.solve(p, sources(5, 0), line(5));
        assertEquals(2.0, r.intensity()[2], 1e-9);
        assertEquals(2.0 * (1.0 / 1.5), r.intensity()[4], 1e-9);
    }

    @Test
    void aChimeFedByAConduitDoesNotStepIntensity() {
        Pitch[] p = {null, Pitch.MIDDLE_C, null, Pitch.HIGH_C, null};
        var r = IntensitySolver.solve(p, sources(5, 0), line(5));
        assertEquals(1.0, r.intensity()[3], 1e-9);
        assertEquals(1.0, r.intensity()[4], 1e-9);
    }

    @Test
    void twoSourcesDisagreeingThroughAChimeStepAreDiscordant() {
        // source, middle C, high C, source: the right-hand source drives high C at 1x, the left at 2x.
        Pitch[] p = {null, Pitch.MIDDLE_C, Pitch.HIGH_C, null};
        var r = IntensitySolver.solve(p, sources(4, 0, 3), line(4));
        assertTrue(r.discordant());
    }

    @Test
    void twoSourcesOnAPlainLineAgree() {
        Pitch[] p = {null, Pitch.MIDDLE_C, null, Pitch.HIGH_G, null};
        var r = IntensitySolver.solve(p, sources(5, 0, 4), line(5));
        assertFalse(r.discordant());
    }

    @Test
    void aLoopThatStepsBackToTheSameIntensityIsFine() {
        // Square loop: 0 source, 1 middle C, 2 high C, 3 middle C, and 3 links back to 1 through a conduit 4?
        // Use a triangle of chimes: middle C - high C - middle C, all touching: ratios agree around the loop.
        Pitch[] p = {null, Pitch.MIDDLE_C, Pitch.HIGH_C, Pitch.MIDDLE_C};
        int[][] adj = {{1}, {0, 2, 3}, {1, 3}, {1, 2}};
        var r = IntensitySolver.solve(p, sources(4, 0), adj);
        assertFalse(r.discordant());
        assertEquals(1.0, r.intensity()[3], 1e-9);
    }

    @Test
    void unreachedPartsStayAtOneWithNoDepth() {
        var r = IntensitySolver.solve(new Pitch[]{null, null}, sources(2), line(2));
        assertArrayEquals(new int[]{-1, -1}, r.depth());
        assertArrayEquals(new double[]{1, 1}, r.intensity(), 1e-9);
    }
}
