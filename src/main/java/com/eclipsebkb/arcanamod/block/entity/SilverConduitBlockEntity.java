package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.NetworkState;
import com.eclipsebkb.arcanamod.block.SilverConduitBlock;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import com.eclipsebkb.arcanamod.registry.ModParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** Silver conduit. Draws nothing; on the client it sends motes along itself, denser under heavier load. */
public class SilverConduitBlockEntity extends ArcanaBlockEntity {
    public SilverConduitBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SILVER_CONDUIT.get(), pos, state);
    }

    public void clientTick() {
        if (level == null || !snapshot.state().isRunning()) return;
        RandomSource random = level.random;
        // Faint drift when idle, steady streams when working; overdraw bunches them up (more, slower).
        float density = snapshot.state() == NetworkState.IDLE ? 0.02f : 0.05f + 0.25f * Math.min(1f, snapshot.ratio());
        if (random.nextFloat() >= density) return;

        Direction.Axis axis = getBlockState().getValue(SilverConduitBlock.AXIS);
        Direction travel = flowFrom != null ? flowFrom.getOpposite()
                : Direction.fromAxisAndDirection(axis, random.nextBoolean() ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE);
        if (travel.getAxis() != axis) travel = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);

        double speed = 0.04 * Math.max(0.25, snapshot.speed());
        double x = worldPosition.getX() + 0.5 - travel.getStepX() * 0.5;
        double y = worldPosition.getY() + 0.5 - travel.getStepY() * 0.5;
        double z = worldPosition.getZ() + 0.5 - travel.getStepZ() * 0.5;
        // Jitter across the conduit's width so streams do not look like a single line.
        double jx = travel.getStepX() == 0 ? (random.nextDouble() - 0.5) * 0.15 : 0;
        double jy = travel.getStepY() == 0 ? (random.nextDouble() - 0.5) * 0.15 : 0;
        double jz = travel.getStepZ() == 0 ? (random.nextDouble() - 0.5) * 0.15 : 0;
        level.addParticle(ModParticles.MOTE.get(), x + jx, y + jy, z + jz,
                travel.getStepX() * speed, travel.getStepY() * speed, travel.getStepZ() * speed);
    }
}
