package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.item.ElixirItem;
import com.eclipsebkb.arcanamod.item.FeltDamperItem;
import com.eclipsebkb.arcanamod.item.TuningForkItem;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArcanaMod.MOD_ID);

    public static final DeferredItem<BlockItem> CELESTIAL_ARRAY = ITEMS.registerSimpleBlockItem(ModBlocks.CELESTIAL_ARRAY);
    public static final DeferredItem<BlockItem> SILVER_CONDUIT = ITEMS.registerSimpleBlockItem(ModBlocks.SILVER_CONDUIT);
    public static final DeferredItem<BlockItem> SIGIL_WHEEL = ITEMS.registerSimpleBlockItem(ModBlocks.SIGIL_WHEEL);
    public static final DeferredItem<BlockItem> ALEMBIC = ITEMS.registerSimpleBlockItem(ModBlocks.ALEMBIC);
    public static final DeferredItem<BlockItem> CHIME = ITEMS.registerSimpleBlockItem(ModBlocks.CHIME);
    public static final DeferredItem<BlockItem> GEODE_RESONATOR = ITEMS.registerSimpleBlockItem(ModBlocks.GEODE_RESONATOR);
    public static final DeferredItem<BlockItem> CRUCIBLE = ITEMS.registerSimpleBlockItem(ModBlocks.CRUCIBLE);

    public static final DeferredItem<TuningForkItem> TUNING_FORK = ITEMS.register("tuning_fork",
            () -> new TuningForkItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<FeltDamperItem> FELT_DAMPER = ITEMS.register("felt_damper",
            () -> new FeltDamperItem(new Item.Properties()));

    /** There is no silver ore: iron left in a crucible under moonlight turns to silver (design doc v2). */
    public static final DeferredItem<Item> SILVER_INGOT = ITEMS.registerSimpleItem("silver_ingot");

    public static final DeferredItem<ElixirItem> ELIXIR_OF_CLEAR_SIGHT = ITEMS.register("elixir_of_clear_sight",
            () -> new ElixirItem(new Item.Properties().stacksTo(16), () -> MobEffects.NIGHT_VISION, 20 * 180));
    public static final DeferredItem<ElixirItem> ELIXIR_OF_FEATHERFALL = ITEMS.register("elixir_of_featherfall",
            () -> new ElixirItem(new Item.Properties().stacksTo(16), () -> MobEffects.SLOW_FALLING, 20 * 90));

    private ModItems() {
    }
}
