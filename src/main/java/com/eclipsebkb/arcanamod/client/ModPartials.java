package com.eclipsebkb.arcanamod.client;

import com.eclipsebkb.arcanamod.ArcanaMod;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Extra block models drawn by renderers rather than as block states. Flywheel registers and bakes them. */
public final class ModPartials {
    public static final PartialModel SIGIL_WHEEL = PartialModel.of(ArcanaMod.id("block/sigil_wheel_wheel"));
    public static final PartialModel CELESTIAL_RING = PartialModel.of(ArcanaMod.id("block/celestial_array_ring"));
    /** The hanging chime, one per pitch: low chimes are long, high chimes short. Indexed by Pitch ordinal. */
    public static final PartialModel[] CHIME = java.util.Arrays.stream(com.eclipsebkb.arcanamod.arcana.Pitch.values())
            .map(p -> PartialModel.of(ArcanaMod.id("block/chime_tube_" + p.getSerializedName())))
            .toArray(PartialModel[]::new);

    /** Touch the class early on the client so the models are known before baking. */
    public static void init() {
    }

    private ModPartials() {
    }
}
