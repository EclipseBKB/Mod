package com.eclipsebkb.arcanamod.arcana;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Arrays;

/**
 * Works out the intensity every part of a network runs at, like gear ratios in a Create kinetic network.
 * Kept free of Minecraft classes so it can be unit tested.
 *
 * <p>Rules: each source drives its neighbours at 1x. When a chime drives a chime directly beside it, intensity
 * is multiplied by the ratio of their pitches (an octave up doubles it). Every other link (conduits, sigil wheels,
 * a chime fed by a conduit) passes intensity on unchanged.
 *
 * <p>If two paths reach the same part at different intensities the network is <b>discordant</b>: the chimes
 * disagree and the network will not run until the player retunes or breaks a link. This is the equivalent of
 * Create refusing two motors that turn the same shaft at different speeds, but nothing breaks.
 */
public final class IntensitySolver {
    private static final double EPSILON = 1e-6;

    /**
     * @param intensity  per part; 1 for parts no source reaches
     * @param depth      hops from the nearest source, or -1 when unreached (chimes use it to stagger their strikes)
     * @param parent     the neighbour index the current arrives from, or -1 for sources and unreached parts
     * @param discordant true when two paths disagree
     */
    public record Result(double[] intensity, int[] depth, int[] parent, boolean discordant) {
    }

    private IntensitySolver() {
    }

    /**
     * @param pitch     chime pitch per part, or null for parts that are not chimes
     * @param source    true for sources
     * @param neighbours connected neighbours of each part (links are two-way)
     */
    public static Result solve(@Nullable Pitch[] pitch, boolean[] source, int[][] neighbours) {
        int n = pitch.length;
        double[] intensity = new double[n];
        int[] depth = new int[n];
        int[] parent = new int[n];
        Arrays.fill(intensity, 1.0);
        Arrays.fill(depth, -1);
        Arrays.fill(parent, -1);
        boolean discordant = false;

        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (source[i]) {
                depth[i] = 0;
                queue.add(i);
            }
        }
        while (!queue.isEmpty()) {
            int a = queue.poll();
            for (int b : neighbours[a]) {
                double next = source[b] ? 1.0 : drive(intensity[a], pitch[a], pitch[b]);
                if (source[b] && source[a]) continue;
                if (depth[b] >= 0) {
                    // Already reached: the two paths must agree. A source always runs at 1x, so the check runs from
                    // its side too (a chime chain between two sources must step back to 1x).
                    double expected = source[b] ? drive(intensity[a], pitch[a], pitch[b]) : next;
                    if (Math.abs(expected - intensity[b]) > EPSILON * Math.max(1.0, intensity[b])) discordant = true;
                    continue;
                }
                intensity[b] = next;
                depth[b] = depth[a] + 1;
                parent[b] = a;
                queue.add(b);
            }
        }
        return new Result(intensity, depth, parent, discordant);
    }

    private static double drive(double from, @Nullable Pitch a, @Nullable Pitch b) {
        return a != null && b != null ? from * a.ratioTo(b) : from;
    }
}
