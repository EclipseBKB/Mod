package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaConnectable;
import com.eclipsebkb.arcanamod.arcana.ArcanaNetworkManager;
import com.eclipsebkb.arcanamod.arcana.ArcanaSnapshot;
import com.eclipsebkb.arcanamod.block.ArcanaPower;
import com.eclipsebkb.arcanamod.block.ArcanaPoweredBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Base for every block entity that carries Arcana. Joins its network on load and leaves it when broken or
 * unloaded. Holds the latest {@link ArcanaSnapshot} from its network, which is synced to clients for rendering.
 */
public abstract class ArcanaBlockEntity extends BlockEntity {
    protected ArcanaSnapshot snapshot = ArcanaSnapshot.DORMANT;
    /** The side the current enters from, or null for sources and unreached parts. */
    @Nullable
    protected Direction flowFrom;
    private boolean flowDirty;

    protected ArcanaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Capacity this part adds to its network, in Ar. Sources override. */
    public double getCapacity() {
        return 0;
    }

    /** Draw this part adds at 1x intensity, in Ar. Devices override. */
    public double getBaseDraw() {
        return 0;
    }

    public boolean isSource() {
        return false;
    }

    public boolean connectsTo(Direction side) {
        BlockState state = getBlockState();
        return state.getBlock() instanceof ArcanaConnectable c && c.connectsTo(state, side);
    }

    public ArcanaSnapshot getSnapshot() {
        return snapshot;
    }

    @Nullable
    public Direction getFlowFrom() {
        return flowFrom;
    }

    public void setFlowFrom(@Nullable Direction from) {
        if (from != flowFrom) {
            flowFrom = from;
            flowDirty = true;
        }
    }

    /** Called by the network on the server when its state changes. */
    public void applySnapshot(ArcanaSnapshot next) {
        boolean changed = !next.equals(snapshot) || flowDirty;
        snapshot = next;
        flowDirty = false;
        if (level == null || level.isClientSide || !changed) return;
        updatePowerState();
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    /** Sets the block's light: lit while working, dimmed in overdraw ("light dims", stage 1), off when dormant. */
    private void updatePowerState() {
        BlockState state = getBlockState();
        if (!(state.getBlock() instanceof ArcanaPoweredBlock) || !state.hasProperty(ArcanaPoweredBlock.POWER)) return;
        ArcanaPower power = ArcanaPower.of(snapshot, isActive());
        if (state.getValue(ArcanaPoweredBlock.POWER) != power) {
            level.setBlock(worldPosition, state.setValue(ArcanaPoweredBlock.POWER, power), Block.UPDATE_ALL);
        }
    }

    /** Whether this part is doing something worth lighting up for. Devices override to mean "working". */
    protected boolean isActive() {
        return snapshot.state().isRunning();
    }

    protected void refreshPowerState() {
        if (level != null && !level.isClientSide) updatePowerState();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) ArcanaNetworkManager.get(server).markDirty(worldPosition);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel server) ArcanaNetworkManager.get(server).markDirty(worldPosition);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level instanceof ServerLevel server) ArcanaNetworkManager.get(server).markDirty(worldPosition);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        // Saves never hold network state (it is rebuilt on load); this only applies to Ponder scenes.
        if (tag.contains("Arcana")) snapshot = ArcanaSnapshot.read(tag.getCompound("Arcana"));
    }

    // --- client sync -------------------------------------------------------------------------------------

    protected void writeClientData(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag net = new CompoundTag();
        snapshot.write(net);
        tag.put("Arcana", net);
        if (flowFrom != null) tag.putByte("FlowFrom", (byte) flowFrom.get3DDataValue());
    }

    protected void readClientData(CompoundTag tag, HolderLookup.Provider registries) {
        snapshot = ArcanaSnapshot.read(tag.getCompound("Arcana"));
        flowFrom = tag.contains("FlowFrom") ? Direction.from3DDataValue(tag.getByte("FlowFrom")) : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        writeClientData(tag, registries);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        super.handleUpdateTag(tag, registries);
        readClientData(tag, registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt,
                             HolderLookup.Provider registries) {
        CompoundTag tag = pkt.getTag();
        loadAdditional(tag, registries);
        readClientData(tag, registries);
    }
}
