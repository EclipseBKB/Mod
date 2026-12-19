package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.recipe.AlembicInput;
import com.eclipsebkb.arcanamod.recipe.AlembicRecipe;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import com.eclipsebkb.arcanamod.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Alembic: the first Arcana consumer. Draws 16 Ar at 1x intensity (draft spec) whenever it is on a network, the way
 * a Create machine adds stress whether or not it is busy. Brews while the network runs, faster at higher intensity
 * (draw scales with it); overdraw slows it.
 */
public class AlembicBlockEntity extends ArcanaBlockEntity implements GeoBlockEntity {
    public static final double BASE_DRAW = 16;
    public static final int REAGENT_SLOTS = 3;
    public static final int OUTPUT_SLOT = 3;
    public static final int SLOT_LIMIT = 16;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation WORKING = RawAnimation.begin().thenLoop("working");

    private final ItemStackHandler items = new ItemStackHandler(REAGENT_SLOTS + 1) {
        @Override
        public int getSlotLimit(int slot) {
            return slot == OUTPUT_SLOT ? 64 : SLOT_LIMIT;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            recipeDirty = true;
        }
    };
    private final IItemHandler automation = new AutomationHandler();
    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

    private float progress;
    private boolean brewing;
    private boolean recipeDirty = true;
    @Nullable
    private RecipeHolder<AlembicRecipe> currentRecipe;

    public AlembicBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALEMBIC.get(), pos, state);
    }

    @Override
    public double getBaseDraw() {
        return BASE_DRAW;
    }

    @Override
    protected boolean isActive() {
        return brewing;
    }

    public IItemHandler getAutomationHandler() {
        return automation;
    }

    public boolean isBrewing() {
        return brewing;
    }

    // --- brewing -----------------------------------------------------------------------------------------

    public void serverTick() {
        if (level == null) return;
        if (recipeDirty) {
            recipeDirty = false;
            currentRecipe = findRecipe().orElse(null);
            if (currentRecipe == null) progress = 0;
        }
        boolean canWork = currentRecipe != null && snapshot.speed() > 0 && outputFits(currentRecipe.value().result());
        if (canWork) {
            // Intensity is the speed of the current: at 2x the alembic brews twice as fast (and draws twice the load).
            progress += snapshot.speed() * (float) effectiveIntensity();
            if (progress >= currentRecipe.value().time()) {
                finish(currentRecipe.value());
                progress = 0;
            }
        }
        setBrewing(canWork);
    }

    private Optional<RecipeHolder<AlembicRecipe>> findRecipe() {
        return level.getRecipeManager().getRecipeFor(ModRecipes.ALEMBIC_TYPE.get(), input(), level);
    }

    private AlembicInput input() {
        List<ItemStack> reagents = new ArrayList<>(REAGENT_SLOTS);
        for (int i = 0; i < REAGENT_SLOTS; i++) reagents.add(items.getStackInSlot(i));
        return new AlembicInput(reagents);
    }

    private boolean outputFits(ItemStack result) {
        ItemStack out = items.getStackInSlot(OUTPUT_SLOT);
        if (out.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize();
    }

    private void finish(AlembicRecipe recipe) {
        int[] slots = recipe.match(input());
        if (slots == null) return;
        ItemStack result = recipe.assemble(input(), level.registryAccess());
        for (int slot : slots) items.extractItem(slot, 1, false);
        items.insertItem(OUTPUT_SLOT, result, false);
        level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6f, 1.2f);
    }

    private void setBrewing(boolean value) {
        if (brewing == value) return;
        brewing = value;
        refreshPowerState();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
    }

    public void clientTick() {
        if (level == null || !brewing) return;
        if (level.random.nextFloat() < 0.15f) {
            level.addParticle(ParticleTypes.BUBBLE_POP, worldPosition.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.2,
                    worldPosition.getY() + 0.85, worldPosition.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.2, 0, 0.02, 0);
        }
    }

    // --- player interaction ------------------------------------------------------------------------------

    /** Adds one reagent; returns what did not fit. */
    public ItemStack insertReagent(ItemStack stack) {
        ItemStack rest = stack;
        for (int i = 0; i < REAGENT_SLOTS && !rest.isEmpty(); i++) {
            if (!items.getStackInSlot(i).isEmpty()) rest = items.insertItem(i, rest, false);
        }
        for (int i = 0; i < REAGENT_SLOTS && !rest.isEmpty(); i++) {
            if (items.getStackInSlot(i).isEmpty()) rest = items.insertItem(i, rest, false);
        }
        return rest;
    }

    public boolean giveOutput(Player player) {
        ItemStack out = items.extractItem(OUTPUT_SLOT, 64, false);
        if (out.isEmpty()) return false;
        if (!player.addItem(out)) player.drop(out, false);
        return true;
    }

    public boolean giveReagents(Player player) {
        boolean gave = false;
        for (int i = 0; i < REAGENT_SLOTS; i++) {
            ItemStack s = items.extractItem(i, 64, false);
            if (s.isEmpty()) continue;
            gave = true;
            if (!player.addItem(s)) player.drop(s, false);
        }
        return gave;
    }

    public void dropContents() {
        if (level == null) return;
        for (int i = 0; i < items.getSlots(); i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(i));
        }
    }

    // --- save / sync -------------------------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", items.serializeNBT(registries));
        tag.putFloat("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Items")) items.deserializeNBT(registries, tag.getCompound("Items"));
        progress = tag.getFloat("Progress");
        recipeDirty = true;
    }

    @Override
    protected void writeClientData(CompoundTag tag, HolderLookup.Provider registries) {
        super.writeClientData(tag, registries);
        tag.putBoolean("Brewing", brewing);
    }

    @Override
    protected void readClientData(CompoundTag tag, HolderLookup.Provider registries) {
        super.readClientData(tag, registries);
        brewing = tag.getBoolean("Brewing");
    }

    // --- GeckoLib ----------------------------------------------------------------------------------------

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "brew", 5, state -> {
            state.setControllerSpeed((float) Math.max(0.3, snapshot.speed() * effectiveIntensity()));
            return state.setAndContinue(brewing ? WORKING : IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return geoCache;
    }

    /** Hoppers may add reagents and take elixirs, never the reverse. */
    private final class AutomationHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == OUTPUT_SLOT ? stack : items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == OUTPUT_SLOT ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot != OUTPUT_SLOT;
        }
    }
}
