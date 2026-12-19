package com.eclipsebkb.arcanamod.arcana;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Implemented by blocks that carry Arcana. Two parts connect when both accept the shared face. */
public interface ArcanaConnectable {
    boolean connectsTo(BlockState state, Direction side);
}
