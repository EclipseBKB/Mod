package com.eclipsebkb.arcanamod.arcana;

import com.eclipsebkb.arcanamod.block.entity.ArcanaBlockEntity;
import com.eclipsebkb.arcanamod.block.entity.ChimeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Tracks every Arcana network in one dimension. Networks are rebuilt by flood fill whenever a part is placed,
 * broken, loaded or unloaded, and ticked once per server tick.
 *
 * <p>Chunk rule (draft spec): a network runs only while every chunk it touches is loaded. If the flood fill
 * reaches an unloaded chunk the network is marked incomplete and shows Dormant, so a friend logging off can
 * never push your half of a shared network into overdraw.
 *
 * <p>Networks are not saved: block entities rejoin when their chunk loads, which rebuilds the graph.
 */
public final class ArcanaNetworkManager {
    /** Larger graphs are suspended rather than walked every edit. Generous for the slice. */
    public static final int MAX_NETWORK_SIZE = 4096;

    private static final Map<ServerLevel, ArcanaNetworkManager> MANAGERS = new IdentityHashMap<>();

    private final ServerLevel level;
    private final Set<BlockPos> dirty = new HashSet<>();
    private final Map<Long, ArcanaNetwork> networks = new HashMap<>();
    private final Map<BlockPos, ArcanaNetwork> byPos = new HashMap<>();
    private long nextId = 1;

    private ArcanaNetworkManager(ServerLevel level) {
        this.level = level;
    }

    public static ArcanaNetworkManager get(ServerLevel level) {
        return MANAGERS.computeIfAbsent(level, ArcanaNetworkManager::new);
    }

    public static void unload(ServerLevel level) {
        MANAGERS.remove(level);
    }

    public static void tickLevel(ServerLevel level) {
        ArcanaNetworkManager manager = MANAGERS.get(level);
        if (manager != null) manager.tick();
    }

    public void markDirty(BlockPos pos) {
        dirty.add(pos.immutable());
    }

    @Nullable
    public ArcanaNetwork networkAt(BlockPos pos) {
        return byPos.get(pos);
    }

    public int networkCount() {
        return networks.size();
    }

    private void tick() {
        if (!dirty.isEmpty()) rebuild();
        for (ArcanaNetwork network : networks.values()) network.tick(level);
    }

    private void rebuild() {
        Set<BlockPos> seeds = new HashSet<>();
        Set<ArcanaNetwork> dissolved = Collections.newSetFromMap(new IdentityHashMap<>());
        for (BlockPos pos : dirty) {
            seeds.add(pos);
            collect(pos, seeds, dissolved);
            for (Direction d : Direction.values()) collect(pos.relative(d), seeds, dissolved);
        }
        dirty.clear();

        // Keep the overdraw debounce of the largest old network, so a small edit does not reset a running stage.
        OverdrawTracker inherited = null;
        int inheritedSize = -1;
        for (ArcanaNetwork n : dissolved) {
            networks.remove(n.id);
            for (BlockPos p : n.positions) byPos.remove(p);
            if (n.size() > inheritedSize) {
                inheritedSize = n.size();
                inherited = n.tracker;
            }
        }

        ArcanaNetwork largest = null;
        for (BlockPos seed : seeds) {
            if (byPos.containsKey(seed)) continue;
            ArcanaBlockEntity be = arcanaAt(seed);
            if (be == null) continue;
            ArcanaNetwork n = floodFill(be);
            networks.put(n.id, n);
            for (BlockPos p : n.positions) byPos.put(p, n);
            if (largest == null || n.size() > largest.size()) largest = n;
        }
        if (largest != null && inherited != null) largest.tracker = inherited;
    }

    private void collect(BlockPos pos, Set<BlockPos> seeds, Set<ArcanaNetwork> dissolved) {
        ArcanaNetwork n = byPos.get(pos);
        if (n != null && dissolved.add(n)) seeds.addAll(n.positions);
    }

    private ArcanaNetwork floodFill(ArcanaBlockEntity start) {
        Map<BlockPos, ArcanaBlockEntity> found = new LinkedHashMap<>();
        ArrayDeque<ArcanaBlockEntity> queue = new ArrayDeque<>();
        boolean complete = true;
        found.put(start.getBlockPos(), start);
        queue.add(start);
        while (!queue.isEmpty()) {
            ArcanaBlockEntity be = queue.poll();
            BlockPos pos = be.getBlockPos();
            for (Direction d : Direction.values()) {
                if (!be.connectsTo(d)) continue;
                BlockPos np = pos.relative(d);
                if (found.containsKey(np)) continue;
                if (!level.isLoaded(np)) {
                    complete = false;
                    continue;
                }
                ArcanaBlockEntity nb = arcanaAt(np);
                if (nb == null || !nb.connectsTo(d.getOpposite())) continue;
                if (found.size() >= MAX_NETWORK_SIZE) {
                    complete = false;
                    continue;
                }
                found.put(np, nb);
                queue.add(nb);
            }
        }
        boolean discordant = assignFlow(found);
        List<ArcanaBlockEntity> members = new ArrayList<>(found.values());
        return new ArcanaNetwork(nextId++, new HashSet<>(found.keySet()), members, complete, discordant);
    }

    /**
     * Breadth-first from every source, so each part knows which side the current enters from (conduits send their
     * motes away from the sources), how intense the current is there (chimes step it like gear ratios) and how
     * many hops it is from a source. Returns true when two chime paths disagree on intensity.
     */
    private static boolean assignFlow(Map<BlockPos, ArcanaBlockEntity> found) {
        List<ArcanaBlockEntity> parts = new ArrayList<>(found.values());
        Map<BlockPos, Integer> index = new HashMap<>();
        for (int i = 0; i < parts.size(); i++) index.put(parts.get(i).getBlockPos(), i);

        int n = parts.size();
        Pitch[] pitch = new Pitch[n];
        boolean[] source = new boolean[n];
        int[][] neighbours = new int[n][];
        for (int i = 0; i < n; i++) {
            ArcanaBlockEntity be = parts.get(i);
            pitch[i] = be instanceof ChimeBlockEntity chime ? chime.getPitch() : null;
            source[i] = be.isSource();
            int[] links = new int[6];
            int count = 0;
            for (Direction d : Direction.values()) {
                if (!be.connectsTo(d)) continue;
                Integer j = index.get(be.getBlockPos().relative(d));
                if (j == null || !parts.get(j).connectsTo(d.getOpposite())) continue;
                links[count++] = j;
            }
            neighbours[i] = Arrays.copyOf(links, count);
        }

        IntensitySolver.Result result = IntensitySolver.solve(pitch, source, neighbours);
        for (int i = 0; i < n; i++) {
            ArcanaBlockEntity be = parts.get(i);
            int p = result.parent()[i];
            Direction from = p < 0 ? null : directionTo(be.getBlockPos(), parts.get(p).getBlockPos());
            be.setPlacement(from, result.intensity()[i], result.depth()[i]);
        }
        return result.discordant();
    }

    @Nullable
    private static Direction directionTo(BlockPos from, BlockPos to) {
        BlockPos d = to.subtract(from);
        return Direction.fromDelta(d.getX(), d.getY(), d.getZ());
    }

    @Nullable
    private ArcanaBlockEntity arcanaAt(BlockPos pos) {
        if (!level.isLoaded(pos)) return null;
        return level.getBlockEntity(pos) instanceof ArcanaBlockEntity be && !be.isRemoved() ? be : null;
    }
}
