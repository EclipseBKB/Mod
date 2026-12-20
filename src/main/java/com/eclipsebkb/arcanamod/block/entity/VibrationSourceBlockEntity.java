package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaMath;
import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A source that catches a vibration but makes nothing on its own (design doc v2: source, vibration, chime, Arcana).
 * A chime beside it turns the vibration into capacity, at 100% on the source's favoured note, 75% on the same note
 * in another octave and 50% otherwise. The favoured note is one of the three middle pitches, seeded per world and
 * per kind of source, and the source hums it faintly now and then.
 */
public abstract class VibrationSourceBlockEntity extends ArcanaBlockEntity {
    private static final int RECOMPUTE_INTERVAL = 20;

    private double cachedOutput;
    private boolean cachedHasChime;
    private long lastComputed = Long.MIN_VALUE / 2;
    private Pitch favoured = Pitch.MIDDLE_C;
    private boolean favouredKnown;
    private int nextHum = -1;

    protected VibrationSourceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Salt for the per-world favoured note, so each kind of source can favour a different note. */
    protected abstract long favouredSalt();

    /** What the source catches right now, in Ar, before a chime turns it into Arcana. Server side only. */
    protected abstract double rawOutput();

    /** The sound this source hums its note with. */
    protected net.minecraft.sounds.SoundEvent humSound() {
        return ModSounds.SOURCE_HUM.get();
    }

    @Override
    public boolean isSource() {
        return true;
    }

    /** The note this source vibrates at most strongly, in this world. */
    public Pitch getFavouredPitch() {
        if (!favouredKnown && level instanceof ServerLevel server) {
            favoured = Pitch.favoured(server.getSeed(), favouredSalt());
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

    /** The best efficiency of any chime beside the source (any side it connects on), or 0 with none. */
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

    /** Strikes the source with a tuning fork: it hums its note clearly, so a player can match a chime to it. */
    public void soundNote() {
        if (level == null) return;
        level.playSound(null, worldPosition, humSound(), SoundSource.BLOCKS, 1.0f, getFavouredPitch().frequency());
    }

    /** Each source hums faintly at its own pitch; this is how players learn its favoured note. */
    public void clientTick() {
        if (level == null) return;
        if (nextHum < 0) nextHum = 40 + level.random.nextInt(120);
        if (--nextHum == 0) {
            nextHum = 160 + level.random.nextInt(200);
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    humSound(), SoundSource.BLOCKS, 0.25f, favoured.frequency(), false);
        }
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
