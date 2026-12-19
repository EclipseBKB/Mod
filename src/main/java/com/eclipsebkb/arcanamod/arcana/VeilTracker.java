package com.eclipsebkb.arcanamod.arcana;

import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side list of Arcana parts on overdrawn networks, with their stage. Parts report here when the server
 * syncs their state; the client veil effects (whispers, shades, spirits, vignette) read it.
 *
 * <p>Lives in common code with no client imports so block entities can call it safely; only the client fills it.
 * All veil effects are client-side only: they cannot touch blocks, items or progress.
 */
public final class VeilTracker {
    private static final Map<BlockPos, Integer> STAGES = new ConcurrentHashMap<>();

    private VeilTracker() {
    }

    public static void update(BlockPos pos, int stage) {
        if (stage > 0) STAGES.put(pos.immutable(), stage);
        else STAGES.remove(pos);
    }

    public static Map<BlockPos, Integer> stages() {
        return STAGES;
    }

    public static void clear() {
        STAGES.clear();
    }
}
