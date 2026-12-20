package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaMath;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * Geode resonator: amethyst clusters on an iron frame that draw earth current from the stone (design doc v2,
 * sources table). Like every source it needs a chime beside it. Its capacity is ordinary Arcana that any device can
 * use, and it is also <b>earth current</b>, which only this source makes and which the stone homunculus needs.
 *
 * <p>Must be built underground: nothing with open sky above or at Y 64 and up. Output rises the deeper it sits,
 * and is steady otherwise (see {@link ArcanaMath#geodeOutput}).
 */
public class GeodeResonatorBlockEntity extends VibrationSourceBlockEntity {
    private static final long FAVOURED_SALT = 0x6E0DE5L;
    private static final DustParticleOptions SPARK = new DustParticleOptions(new Vector3f(0.70f, 0.45f, 0.95f), 0.6f);

    public GeodeResonatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GEODE_RESONATOR.get(), pos, state);
    }

    @Override
    protected long favouredSalt() {
        return FAVOURED_SALT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent humSound() {
        return com.eclipsebkb.arcanamod.registry.ModSounds.GEODE_HUM.get();
    }

    @Override
    public boolean producesEarthCurrent() {
        return true;
    }

    @Override
    protected double rawOutput() {
        return ArcanaMath.geodeOutput(worldPosition.getY(), level.canSeeSky(worldPosition.above()));
    }

    @Override
    public void clientTick() {
        super.clientTick();
        if (level == null || !snapshot.state().isRunning()) return;
        // Faint violet sparks drift off the clusters while the current runs: it hums in the dark.
        if (level.random.nextFloat() < 0.08f) {
            level.addParticle(SPARK,
                    worldPosition.getX() + 0.2 + level.random.nextDouble() * 0.6,
                    worldPosition.getY() + 0.5 + level.random.nextDouble() * 0.45,
                    worldPosition.getZ() + 0.2 + level.random.nextDouble() * 0.6, 0, 0.01, 0);
        }
    }
}
