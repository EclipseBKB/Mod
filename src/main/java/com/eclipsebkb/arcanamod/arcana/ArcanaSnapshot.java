package com.eclipsebkb.arcanamod.arcana;

import net.minecraft.nbt.CompoundTag;

/**
 * What a network tells each of its parts, so the client can draw the network's state.
 *
 * @param speed      device work speed as a fraction of full speed (1 normally, lower in overdraw)
 * @param discordant    two chime paths disagree on intensity, so the network will not run (shown as Dormant)
 * @param earthCapacity the part of {@code capacity} that is earth current (from geode resonators)
 * @param earthLoad     the part of {@code load} drawn by devices that only run on earth current
 */
public record ArcanaSnapshot(NetworkState state, int stage, float capacity, float load, float speed, boolean discordant,
                             float earthCapacity, float earthLoad) {
    public static final ArcanaSnapshot DORMANT = new ArcanaSnapshot(NetworkState.DORMANT, 0, 0, 0, 0, false);

    public ArcanaSnapshot(NetworkState state, int stage, float capacity, float load, float speed) {
        this(state, stage, capacity, load, speed, false);
    }

    public ArcanaSnapshot(NetworkState state, int stage, float capacity, float load, float speed, boolean discordant) {
        this(state, stage, capacity, load, speed, discordant, 0, 0);
    }

    /**
     * Whether a device that needs earth current (the homunculus) may run: the network runs and its earth current
     * covers every such device's draw. This is the hook those devices check alongside {@link #speed()}.
     */
    public boolean earthCurrentRuns() {
        return state.isRunning() && !discordant && ArcanaMath.earthCurrentSuffices(earthCapacity, earthLoad);
    }

    /** Pitch multiplier for chimes on this network: they sag flat under strain. */
    public float detune() {
        return discordant ? 0.9f : ArcanaMath.detune(state, stage);
    }

    /** True when the network is under strain (near capacity or overdrawn) or out of tune. */
    public boolean strained() {
        return discordant || state == NetworkState.NEAR_CAPACITY || state == NetworkState.OVERDRAWN;
    }

    public float ratio() {
        return (float) Math.min(ArcanaMath.ratio(load, capacity), 9.99);
    }

    public float wheelSpin() {
        return (float) ArcanaMath.wheelSpin(state, capacity, load, speed);
    }

    public void write(CompoundTag tag) {
        tag.putByte("State", (byte) state.ordinal());
        tag.putByte("Stage", (byte) stage);
        tag.putFloat("Capacity", capacity);
        tag.putFloat("Load", load);
        tag.putFloat("Speed", speed);
        if (discordant) tag.putBoolean("Discordant", true);
        if (earthCapacity > 0) tag.putFloat("EarthCapacity", earthCapacity);
        if (earthLoad > 0) tag.putFloat("EarthLoad", earthLoad);
    }

    public static ArcanaSnapshot read(CompoundTag tag) {
        if (!tag.contains("State")) return DORMANT;
        return new ArcanaSnapshot(NetworkState.byId(tag.getByte("State")), tag.getByte("Stage"),
                tag.getFloat("Capacity"), tag.getFloat("Load"), tag.getFloat("Speed"),
                tag.getBoolean("Discordant"), tag.getFloat("EarthCapacity"), tag.getFloat("EarthLoad"));
    }

    /** True when the change is worth a packet: a new state or stage, or a visible shift in the numbers. */
    public boolean differsVisibly(ArcanaSnapshot other) {
        return state != other.state || stage != other.stage || discordant != other.discordant
                || Math.abs(capacity - other.capacity) > 0.5f
                || Math.abs(load - other.load) > 0.5f
                || Math.abs(earthCapacity - other.earthCapacity) > 0.5f
                || Math.abs(earthLoad - other.earthLoad) > 0.5f;
    }
}
