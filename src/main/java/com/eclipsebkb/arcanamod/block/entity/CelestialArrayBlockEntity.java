package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaMath;
import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import com.eclipsebkb.arcanamod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Celestial array: catches a vibration from the sun by day and the moon by night. On its own it does nothing
 * (design doc v2: source, vibration, chime, Arcana); a chime beside it turns the vibration into capacity.
 *
 * <p>Raw output (draft spec numbers): 64 Ar by day; 32 to 96 Ar by night with the moon phase; dips at dawn and
 * dusk; reduced in rain and storms; zero without open sky above. That is multiplied by how well the best chime
 * beside it matches the array's favoured note: 100% on the note, 75% on the same note in another octave, 50%
 * otherwise. The favoured note is one of the three middle pitches, seeded per world, and the array hums it faintly.
 */
public class CelestialArrayBlockEntity extends ArcanaBlockEntity {
    private static final int RECOMPUTE_INTERVAL = 20;
    /** Salt for the per-world favoured note, so other sources can favour different notes. */
    private static final long FAVOURED_SALT = 0xCE1E5717AL;

    private double cachedOutput;
    private boolean cachedHasChime;
    private long lastComputed = Long.MIN_VALUE / 2;
    private Pitch favoured = Pitch.MIDDLE_C;
    private boolean favouredKnown;

    private float ringAngle;
    private float prevRingAngle;
    private int nextHum = -1;

    public CelestialArrayBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CELESTIAL_ARRAY.get(), pos, state);
    }

    @Override
    public boolean isSource() {
        return true;
    }

    /** The note this array vibrates at most strongly, in this world. */
    public Pitch getFavouredPitch() {
        if (!favouredKnown && level instanceof ServerLevel server) {
            favoured = Pitch.favoured(server.getSeed(), FAVOURED_SALT);
            favouredKnown = true;
        }
        return favoured;
    }

    @Override
    public double getCapacity() {
        if (level == null) return 0;
        long now = level.getGameTime();
        if (now - lastComputed >= RECOMPUTE_INTERVAL) {
            lastComputed = now;
            double efficiency = bestChimeEfficiency();
            cachedHasChime = efficiency > 0;
            cachedOutput = efficiency > 0 ? rawOutput() * efficiency : 0;
        }
        return cachedOutput;
    }

    @Override
    protected void onNetworkRebuilt() {
        lastComputed = Long.MIN_VALUE / 2;
    }

    /** What the array catches from the sky, before a chime turns it into Arcana. */
    private double rawOutput() {
        if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling()) return 0;
        if (!level.canSeeSky(worldPosition.above())) return 0;
        return ArcanaMath.celestialOutput(level.getDayTime(), level.getMoonBrightness(),
                level.isRaining(), level.isThundering());
    }

    /** The best efficiency of any chime beside the array (any side it connects on), or 0 with none. */
    private double bestChimeEfficiency() {
        double best = 0;
        Pitch fav = getFavouredPitch();
        for (Direction d : Direction.values()) {
            if (!connectsTo(d)) continue;
            BlockPos np = worldPosition.relative(d);
            if (!level.isLoaded(np)) continue;
            if (level.getBlockEntity(np) instanceof ChimeBlockEntity chime && !chime.isRemoved()) {
                best = Math.max(best, ArcanaMath.chimeEfficiency(fav, chime.getPitch()));
            }
        }
        return best;
    }

    @Override
    public MutableComponent readout() {
        MutableComponent line = super.readout();
        if (level != null && !level.isClientSide) {
            getCapacity();
            if (!cachedHasChime) line.append(Component.translatable("arcanamod.readout.no_chime"));
        }
        return line;
    }

    /** Strikes the array with a tuning fork: it hums its note clearly, so a player can match a chime to it. */
    public void soundNote() {
        if (level == null) return;
        level.playSound(null, worldPosition, ModSounds.SOURCE_HUM.get(), SoundSource.BLOCKS, 1.0f, getFavouredPitch().frequency());
    }

    public void clientTick() {
        if (level == null) return;
        prevRingAngle = ringAngle;
        // The rings track the sky: they follow the sun's (or moon's) arc, easing towards it.
        float sky = level.getTimeOfDay(1.0f) * 360f;
        float target = snapshot.state().isRunning() ? sky : ringAngle;
        ringAngle += Mth.wrapDegrees(target - ringAngle) * 0.05f;

        // Each source hums faintly at its own pitch; this is how players learn its favoured note.
        if (nextHum < 0) nextHum = 40 + level.random.nextInt(120);
        if (--nextHum == 0) {
            nextHum = 160 + level.random.nextInt(200);
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    ModSounds.SOURCE_HUM.get(), SoundSource.BLOCKS, 0.25f, favoured.frequency(), false);
        }
    }

    public float getRingAngle(float partialTick) {
        return prevRingAngle + Mth.wrapDegrees(ringAngle - prevRingAngle) * partialTick;
    }

    @Override
    protected void writeClientData(CompoundTag tag, HolderLookup.Provider registries) {
        super.writeClientData(tag, registries);
        tag.putByte("Favoured", (byte) getFavouredPitch().ordinal());
    }

    @Override
    protected void readClientData(CompoundTag tag, HolderLookup.Provider registries) {
        super.readClientData(tag, registries);
        if (tag.contains("Favoured")) favoured = Pitch.byId(tag.getByte("Favoured"));
    }
}
