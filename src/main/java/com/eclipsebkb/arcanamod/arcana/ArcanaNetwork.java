package com.eclipsebkb.arcanamod.arcana;

import com.eclipsebkb.arcanamod.block.entity.ArcanaBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.List;
import java.util.Set;

/**
 * One connected set of Arcana parts. Like a Create kinetic network: sources add capacity, devices add load,
 * nothing is stored, and the whole set shares one state.
 */
public final class ArcanaNetwork {
    private static final int SYNC_INTERVAL = 10;

    final long id;
    final Set<BlockPos> positions;
    final List<ArcanaBlockEntity> members;
    /** False when the network reaches into an unloaded chunk; the whole network is then suspended. */
    final boolean complete;
    /** Two chime paths disagree on intensity: the network will not run until retuned. */
    final boolean discordant;
    OverdrawTracker tracker = new OverdrawTracker();

    private ArcanaSnapshot lastSent;
    private long lastSyncTime = -SYNC_INTERVAL;

    ArcanaNetwork(long id, Set<BlockPos> positions, List<ArcanaBlockEntity> members, boolean complete, boolean discordant) {
        this.id = id;
        this.positions = positions;
        this.members = members;
        this.complete = complete;
        this.discordant = discordant;
    }

    public boolean isDiscordant() {
        return discordant;
    }

    public int size() {
        return members.size();
    }

    void tick(ServerLevel level) {
        double capacity = 0;
        double load = 0;
        double earthCapacity = 0;
        double earthLoad = 0;
        if (complete) {
            for (ArcanaBlockEntity be : members) {
                double cap = be.getCapacity();
                capacity += cap;
                if (be.producesEarthCurrent()) earthCapacity += cap;
                double draw = be.getBaseDraw();
                if (draw > 0) {
                    double deviceLoad = ArcanaMath.deviceLoad(draw, be.getIntensity());
                    load += deviceLoad;
                    if (be.needsEarthCurrent()) earthLoad += deviceLoad;
                }
            }
        }
        boolean runnable = complete && !discordant;
        int previousStage = tracker.stage();
        int stage;
        double ratio = ArcanaMath.ratio(load, capacity);
        if (!runnable || capacity <= 0) {
            tracker.reset();
            stage = 0;
        } else {
            stage = tracker.update(ratio, 1);
        }
        NetworkState state = ArcanaMath.state(runnable, capacity, load, stage);
        double speed = state.isRunning() ? ArcanaMath.speedMultiplier(stage, ratio) : 0;
        ArcanaSnapshot snapshot = new ArcanaSnapshot(state, stage, (float) capacity, (float) load, (float) speed, discordant,
                (float) earthCapacity, (float) earthLoad);

        long now = level.getGameTime();
        boolean urgent = lastSent == null || lastSent.state() != state || lastSent.stage() != stage;
        if (urgent || (now - lastSyncTime >= SYNC_INTERVAL && snapshot.differsVisibly(lastSent))) {
            for (ArcanaBlockEntity be : members) be.applySnapshot(snapshot);
            lastSent = snapshot;
            lastSyncTime = now;
        }

        if (stage >= 1 && previousStage == 0) onOverdrawStarted(level);
    }

    /** Stage 1: the hum wavers. A low, sour resonance from each source so players hear the problem first. */
    private void onOverdrawStarted(ServerLevel level) {
        for (ArcanaBlockEntity be : members) {
            if (be.isSource()) {
                BlockPos p = be.getBlockPos();
                level.playSound(null, p, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, 0.5f);
            }
        }
    }
}
