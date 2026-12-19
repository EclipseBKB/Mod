package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaMath;
import com.eclipsebkb.arcanamod.arcana.ArcanaNetworkManager;
import com.eclipsebkb.arcanamod.arcana.ArcanaSnapshot;
import com.eclipsebkb.arcanamod.arcana.NetworkState;
import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.block.ChimeBlock;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import com.eclipsebkb.arcanamod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A chime's behaviour.
 *
 * <p><b>Sound is the readout.</b> Chimes do not ring constantly. A healthy network settles into a quiet resonance
 * on a shared beat; chimes strike a full, clear ring only when something changes (the network starting up, being
 * retuned) and a sour, flat ring when strain sets in. Rings are sent as block events so every nearby client hears
 * and sees the same strike, staggered by distance from the source so the ring visibly travels chime to chime.
 * On the client, chime sounds are capped per tick so a large build sounds like music rather than noise.
 *
 * <p><b>Animation.</b> The chime swings towards the neighbour it drives: pitch sets the period (high chimes swing
 * fast and short, low ones slow and long), load sets the amplitude, and strain pushes swings out of step.
 */
public class ChimeBlockEntity extends ArcanaBlockEntity {
    public static final int EVENT_RING = 1;
    /** Ticks between one chime's strike and the next one along: the ring travels at this pace. */
    public static final int STEP_TICKS = 3;
    /** The shared beat for the quiet resonance, in ticks. */
    public static final int BEAT_TICKS = 80;

    private static final int MAX_SOUNDS_PER_TICK = 4;
    private static long budgetTick = Long.MIN_VALUE;
    private static int budgetUsed;

    // client animation state
    private float amplitude;
    private float prevAmplitude;
    private float impulse;
    private float prevImpulse;
    private float jitter;
    private float prevJitter;
    private int pendingStrike = -1;
    private boolean pendingSour;
    private Direction strikeSide = Direction.NORTH;

    public ChimeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHIME.get(), pos, state);
    }

    public Pitch getPitch() {
        return getBlockState().getValue(ChimeBlock.PITCH);
    }

    public boolean isDamped() {
        return getBlockState().getValue(ChimeBlock.DAMPED);
    }

    @Override
    public MutableComponent readout() {
        MutableComponent line = super.readout();
        line.append(Component.translatable("arcanamod.readout.pitch",
                Component.translatable("arcanamod.pitch." + getPitch().getSerializedName())));
        if (isDamped()) line.append(Component.translatable("arcanamod.readout.damped"));
        return line;
    }

    // --- server --------------------------------------------------------------------------------------------

    /** Retunes this chime (tuning fork). The network rebuilds, since intensities downstream change. */
    public void retune(Pitch pitch) {
        if (!(level instanceof ServerLevel server) || pitch == getPitch()) return;
        server.setBlock(worldPosition, getBlockState().setValue(ChimeBlock.PITCH, pitch), Block.UPDATE_ALL);
        ArcanaNetworkManager.get(server).markDirty(worldPosition);
        ring(0, false);
    }

    @Override
    public void applySnapshot(ArcanaSnapshot next) {
        ArcanaSnapshot prev = snapshot;
        super.applySnapshot(next);
        if (level == null || level.isClientSide) return;
        boolean started = !prev.state().isRunning() && next.state().isRunning();
        boolean strainSetIn = (next.state() == NetworkState.NEAR_CAPACITY && prev.state() != NetworkState.NEAR_CAPACITY
                && prev.state() != NetworkState.OVERDRAWN)
                || next.stage() > prev.stage()
                || (next.discordant() && !prev.discordant());
        if (strainSetIn) ring(Math.max(0, depth) * STEP_TICKS, true);
        else if (started) ring(Math.max(0, depth) * STEP_TICKS, false);
    }

    private void ring(int delay, boolean sour) {
        if (level == null) return;
        level.blockEvent(worldPosition, getBlockState().getBlock(), EVENT_RING, Math.min(delay, 120) | (sour ? 0x100 : 0));
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != EVENT_RING) return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) {
            pendingStrike = param & 0xFF;
            pendingSour = (param & 0x100) != 0;
        }
        return true;
    }

    // --- client --------------------------------------------------------------------------------------------

    public void clientTick() {
        if (level == null) return;
        long time = level.getGameTime();
        prevAmplitude = amplitude;
        prevImpulse = impulse;
        prevJitter = jitter;

        float target = ArcanaMath.chimeSwingAmplitude(snapshot.state(), snapshot.ratio());
        if (isDamped()) target *= 0.35f;
        amplitude = Mth.lerp(0.05f, amplitude, target);
        impulse *= 0.93f;
        if (snapshot.strained() && snapshot.state().isRunning()) {
            // Out of step: each chime's phase wanders on its own.
            jitter += (level.random.nextFloat() - 0.5f) * 0.35f;
            jitter = Mth.clamp(jitter, -1.6f, 1.6f);
        } else {
            jitter *= 0.95f;
        }

        if (pendingStrike >= 0 && pendingStrike-- == 0) strike(pendingSour);

        if (time % 20 == 0) strikeSide = findStrikeSide();

        if (snapshot.state().isRunning() && !snapshot.discordant() && !isDamped()) {
            long offset = (Math.max(0, depth) * (long) STEP_TICKS) % BEAT_TICKS;
            if (Math.floorMod(time - offset, (long) BEAT_TICKS) == 0) {
                // Strained resonance turns uneven (skips beats) and sour (flat and wobbling).
                boolean skip = snapshot.strained() && level.random.nextFloat() < 0.35f;
                if (!skip) {
                    float wobble = snapshot.strained() ? (level.random.nextFloat() - 0.5f) * 0.04f : 0f;
                    playLocal(ModSounds.CHIME_RESONANCE.get(), 0.12f, getPitch().frequency() * (snapshot.detune() + wobble));
                }
            }
        }
    }

    private void strike(boolean sour) {
        impulse = sour ? 12f : 9f;
        if (isDamped()) {
            impulse *= 0.3f;
            return;
        }
        float pitch = getPitch().frequency() * (sour ? snapshot.detune() : 1f);
        playLocal(ModSounds.CHIME_RING.get(), sour ? 0.7f : 0.9f, pitch);
    }

    private void playLocal(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        if (level == null || !takeSoundBudget(level.getGameTime())) return;
        level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                sound, SoundSource.BLOCKS, volume, pitch, false);
    }

    private static synchronized boolean takeSoundBudget(long tick) {
        if (tick != budgetTick) {
            budgetTick = tick;
            budgetUsed = 0;
        }
        return budgetUsed++ < MAX_SOUNDS_PER_TICK;
    }

    /** The side of the housing the chime strikes: towards the neighbour it drives, along the flow. */
    private Direction findStrikeSide() {
        if (flowFrom != null && flowFrom.getAxis().isHorizontal()) return flowFrom.getOpposite();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            if (d == flowFrom) continue;
            if (level.getBlockEntity(worldPosition.relative(d)) instanceof ArcanaBlockEntity be && be.connectsTo(d.getOpposite())) {
                return d;
            }
        }
        return Direction.NORTH;
    }

    public Direction getStrikeSide() {
        return strikeSide;
    }

    /**
     * Swing angle in degrees, positive towards {@link #getStrikeSide()}. Chimes on one network share a beat,
     * offset by their distance from the source so the swing passes along the chain.
     */
    public float getSwing(float partialTick) {
        if (level == null) return 0;
        float amp = Mth.lerp(partialTick, prevAmplitude, amplitude);
        float imp = Mth.lerp(partialTick, prevImpulse, impulse);
        float jit = Mth.lerp(partialTick, prevJitter, jitter);
        float t = level.getGameTime() + partialTick - Math.max(0, depth) * STEP_TICKS;
        float period = ArcanaMath.chimeSwingPeriod(getPitch());
        float phase = (float) (2 * Math.PI * t / period) + jit;
        return (amp + imp) * Mth.sin(phase);
    }
}
