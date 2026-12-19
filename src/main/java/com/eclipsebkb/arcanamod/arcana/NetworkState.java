package com.eclipsebkb.arcanamod.arcana;

/**
 * The five readable states every Arcana part shows (design doc, "How the network looks and feels").
 */
public enum NetworkState {
    /** No running source, or the network is suspended because part of it sits in an unloaded chunk. */
    DORMANT,
    /** Sources run but nothing draws. */
    IDLE,
    /** Load is comfortably under capacity. */
    WORKING,
    /** Load is close to capacity: a warning only. */
    NEAR_CAPACITY,
    /** Load is over capacity; see {@link OverdrawTracker#stage()} for how far. */
    OVERDRAWN;

    public boolean isRunning() {
        return this != DORMANT;
    }

    private static final NetworkState[] VALUES = values();

    public static NetworkState byId(int id) {
        return id >= 0 && id < VALUES.length ? VALUES[id] : DORMANT;
    }
}
