package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaMath;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Celestial array: adds capacity from the sun by day and the moon by night. Output (draft spec numbers):
 * 64 Ar by day; 32 to 96 Ar by night with the moon phase; dips at dawn and dusk; reduced in rain and storms;
 * zero without open sky above.
 */
public class CelestialArrayBlockEntity extends ArcanaBlockEntity {
    private static final int RECOMPUTE_INTERVAL = 20;

    private double cachedOutput;
    private long lastComputed = -RECOMPUTE_INTERVAL;

    private float ringAngle;
    private float prevRingAngle;

    public CelestialArrayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CELESTIAL_ARRAY.get(), pos, state);
    }

    @Override
    public boolean isSource() {
        return true;
    }

    @Override
    public double getCapacity() {
        if (level == null) return 0;
        long now = level.getGameTime();
        if (now - lastComputed >= RECOMPUTE_INTERVAL) {
            lastComputed = now;
            cachedOutput = computeOutput();
        }
        return cachedOutput;
    }

    private double computeOutput() {
        if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling()) return 0;
        if (!level.canSeeSky(worldPosition.above())) return 0;
        return ArcanaMath.celestialOutput(level.getDayTime(), level.getMoonBrightness(),
                level.isRaining(), level.isThundering());
    }

    public void clientTick() {
        if (level == null) return;
        prevRingAngle = ringAngle;
        // The rings track the sky: they follow the sun's (or moon's) arc, easing towards it.
        float sky = level.getTimeOfDay(1.0f) * 360f;
        float target = snapshot.state().isRunning() ? sky : ringAngle;
        ringAngle += Mth.wrapDegrees(target - ringAngle) * 0.05f;
    }

    public float getRingAngle(float partialTick) {
        return prevRingAngle + Mth.wrapDegrees(ringAngle - prevRingAngle) * partialTick;
    }
}
