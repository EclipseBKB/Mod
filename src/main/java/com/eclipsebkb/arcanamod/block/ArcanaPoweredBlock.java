package com.eclipsebkb.arcanamod.block;

import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Marker for Arcana blocks that glow with the network's state. */
public interface ArcanaPoweredBlock {
    EnumProperty<ArcanaPower> POWER = EnumProperty.create("power", ArcanaPower.class);
}
