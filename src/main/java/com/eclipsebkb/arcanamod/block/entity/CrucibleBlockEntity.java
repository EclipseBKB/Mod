package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.ArcanaMath;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import com.eclipsebkb.arcanamod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Holds iron that slowly turns to silver under moonlight, one ingot at a time. Iron drinks the moon only at night,
 * under open sky, out of the rain, and in a world with a moon; a full moon works four times as fast as a new one
 * (see {@link ArcanaMath#moonlightRate}).
 */
public class CrucibleBlockEntity extends BlockEntity {
    /** Most iron, and most silver, the crucible holds at once. */
    public static final int CAPACITY = 8;
    private static final int CHECK_INTERVAL = 20;

    private int iron;
    private int silver;
    /** Moonlit ticks (at full-moon speed) put into the ingot being turned. */
    private float progress;
    /** Client copy of whether the moon is working on the iron right now, for particles. */
    private boolean drinking;

    private final IItemHandler automation = new AutomationHandler();

    public CrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRUCIBLE.get(), pos, state);
    }

    public int getIron() {
        return iron;
    }

    public int getSilver() {
        return silver;
    }

    public float getProgress() {
        return progress / ArcanaMath.SILVER_TICKS_PER_INGOT;
    }

    public boolean isDrinking() {
        return drinking;
    }

    public IItemHandler getAutomationHandler() {
        return automation;
    }

    /** How fast the moon is working on the iron here, right now (0 when it is not). */
    public double moonlightRate() {
        if (level == null) return 0;
        if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling()) return 0;
        BlockPos above = worldPosition.above();
        if (!level.canSeeSky(above)) return 0;
        return ArcanaMath.moonlightRate(level.getDayTime(), level.getMoonBrightness(), level.isRainingAt(above));
    }

    public void serverTick() {
        if (level == null || level.getGameTime() % CHECK_INTERVAL != 0) return;
        double rate = iron > 0 && silver < CAPACITY ? moonlightRate() : 0;
        if (rate > 0) {
            progress += (float) (rate * CHECK_INTERVAL);
            if (progress >= ArcanaMath.SILVER_TICKS_PER_INGOT) {
                progress -= ArcanaMath.SILVER_TICKS_PER_INGOT;
                iron--;
                silver++;
                if (iron == 0 || silver >= CAPACITY) progress = 0;
                level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.4f);
                changed();
            } else {
                setChanged();
            }
        }
        boolean nowDrinking = rate > 0;
        if (nowDrinking != drinking) {
            drinking = nowDrinking;
            changed();
        }
    }

    public void clientTick() {
        if (level == null || !drinking) return;
        // Moonlight settles into the crucible as faint pale motes.
        if (level.random.nextFloat() < 0.12f) {
            level.addParticle(ParticleTypes.END_ROD,
                    worldPosition.getX() + 0.3 + level.random.nextDouble() * 0.4,
                    worldPosition.getY() + 1.1 + level.random.nextDouble() * 0.6,
                    worldPosition.getZ() + 0.3 + level.random.nextDouble() * 0.4, 0, -0.03, 0);
        }
    }

    // --- player interaction ------------------------------------------------------------------------------

    /** Adds up to {@code count} iron ingots and returns how many were taken. */
    public int addIron(int count) {
        int added = Math.min(count, CAPACITY - iron);
        if (added <= 0) return 0;
        iron += added;
        changed();
        return added;
    }

    public boolean giveSilver(Player player) {
        if (silver == 0) return false;
        give(player, new ItemStack(ModItems.SILVER_INGOT.get(), silver));
        silver = 0;
        changed();
        return true;
    }

    /** Takes the iron back. The ingot being turned loses its progress. */
    public boolean giveIron(Player player) {
        if (iron == 0) return false;
        give(player, new ItemStack(Items.IRON_INGOT, iron));
        iron = 0;
        progress = 0;
        changed();
        return true;
    }

    private static void give(Player player, ItemStack stack) {
        if (!player.addItem(stack)) player.drop(stack, false);
    }

    /** "3 iron · 1 silver · drinking the moon (40%)", or why it is not. */
    public MutableComponent readout() {
        MutableComponent line = Component.translatable("arcanamod.crucible.contents", iron, silver);
        String status;
        if (iron == 0) status = "empty";
        else if (silver >= CAPACITY) status = "full";
        else if (moonlightRate() > 0) status = "drinking";
        else if (!level.canSeeSky(worldPosition.above())) status = "no_sky";
        else status = "waiting";
        line.append(Component.translatable("arcanamod.crucible." + status, Math.round(getProgress() * 100)));
        return line.withStyle(ChatFormatting.GRAY);
    }

    public void dropContents() {
        if (level == null) return;
        double x = worldPosition.getX(), y = worldPosition.getY(), z = worldPosition.getZ();
        if (iron > 0) Containers.dropItemStack(level, x, y, z, new ItemStack(Items.IRON_INGOT, iron));
        if (silver > 0) Containers.dropItemStack(level, x, y, z, new ItemStack(ModItems.SILVER_INGOT.get(), silver));
        iron = 0;
        silver = 0;
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    // --- save / sync -------------------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Iron", iron);
        tag.putInt("Silver", silver);
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        iron = Math.clamp(tag.getInt("Iron"), 0, CAPACITY);
        silver = Math.clamp(tag.getInt("Silver"), 0, CAPACITY);
        progress = tag.getFloat("Progress");
        drinking = tag.getBoolean("Drinking");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        tag.putBoolean("Drinking", drinking);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Hoppers may add iron and take silver, never the reverse. Slot 0 is iron, slot 1 is silver. */
    private final class AutomationHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? (iron > 0 ? new ItemStack(Items.IRON_INGOT, iron) : ItemStack.EMPTY)
                    : (silver > 0 ? new ItemStack(ModItems.SILVER_INGOT.get(), silver) : ItemStack.EMPTY);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0 || !stack.is(Items.IRON_INGOT)) return stack;
            int fits = Math.min(stack.getCount(), CAPACITY - iron);
            if (fits <= 0) return stack;
            if (!simulate) addIron(fits);
            return stack.copyWithCount(stack.getCount() - fits);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 1 || silver == 0 || amount <= 0) return ItemStack.EMPTY;
            int taken = Math.min(amount, silver);
            if (!simulate) {
                silver -= taken;
                changed();
            }
            return new ItemStack(ModItems.SILVER_INGOT.get(), taken);
        }

        @Override
        public int getSlotLimit(int slot) {
            return CAPACITY;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && stack.is(Items.IRON_INGOT);
        }
    }
}
