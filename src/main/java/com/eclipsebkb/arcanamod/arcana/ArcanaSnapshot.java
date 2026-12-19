package com.eclipsebkb.arcanamod.arcana;

import net.minecraft.nbt.CompoundTag;

/**
 * What a network tells each of its parts, so the client can draw the network's state.
 *
 * @param speed device work speed as a fraction of full speed (1 normally, lower in overdraw)
 */
public record ArcanaSnapshot(NetworkState state, int stage, float capacity, float load, float speed) {
    public static final ArcanaSnapshot DORMANT = new ArcanaSnapshot(NetworkState.DORMANT, 0, 0, 0, 0);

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
    }

    public static ArcanaSnapshot read(CompoundTag tag) {
        if (!tag.contains("State")) return DORMANT;
        return new ArcanaSnapshot(NetworkState.byId(tag.getByte("State")), tag.getByte("Stage"),
                tag.getFloat("Capacity"), tag.getFloat("Load"), tag.getFloat("Speed"));
    }

    /** True when the change is worth a packet: a new state or stage, or a visible shift in the numbers. */
    public boolean differsVisibly(ArcanaSnapshot other) {
        return state != other.state || stage != other.stage
                || Math.abs(capacity - other.capacity) > 0.5f
                || Math.abs(load - other.load) > 0.5f;
    }
}
