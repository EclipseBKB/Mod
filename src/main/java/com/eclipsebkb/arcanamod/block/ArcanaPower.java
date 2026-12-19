package com.eclipsebkb.arcanamod.block;

import com.eclipsebkb.arcanamod.arcana.ArcanaSnapshot;
import com.eclipsebkb.arcanamod.arcana.NetworkState;
import net.minecraft.util.StringRepresentable;

/** Block-state light level for Arcana parts. */
public enum ArcanaPower implements StringRepresentable {
    OFF("off", 0),
    DIM("dim", 3),
    LIT("lit", 7);

    private final String name;
    private final int light;

    ArcanaPower(String name, int light) {
        this.name = name;
        this.light = light;
    }

    public int light() {
        return light;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public static ArcanaPower of(ArcanaSnapshot snapshot, boolean active) {
        if (snapshot.state() == NetworkState.OVERDRAWN) return DIM;
        if (!snapshot.state().isRunning() || !active) return OFF;
        return LIT;
    }
}
