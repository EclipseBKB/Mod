package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaMath;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Celestial array: catches a vibration from the sun by day and the moon by night, which a chime beside it turns
 * into Arcana (see {@link VibrationSourceBlockEntity}).
 *
 * <p>Raw output (draft spec numbers): 64 Ar by day; 32 to 96 Ar by night with the moon phase; dips at dawn and
 * dusk; reduced in rain and storms; zero without open sky above.
 */
public class CelestialArrayBlockEntity extends VibrationSourceBlockEntity {
    private static final long FAVOURED_SALT = 0xCE1E5717AL;

    private float ringAngle;
    private float prevRingAngle;

    public CelestialArrayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CELESTIAL_ARRAY.get(), pos, state);
    }

    @Override
    protected long favouredSalt() {
        return FAVOURED_SALT;
    }

    @Override
    protected double rawOutput() {
        if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling()) return 0;
        if (!level.canSeeSky(worldPosition.above())) return 0;
        return ArcanaMath.celestialOutput(level.getDayTime(), level.getMoonBrightness(),
                level.isRaining(), level.isThundering());
    }

    @Override
    public void clientTick() {
        super.clientTick();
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
