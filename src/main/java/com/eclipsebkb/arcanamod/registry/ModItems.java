package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.item.ElixirItem;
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

    /** Placeholder source of silver until the moonlight crucible exists (design doc: iron that "drinks the moon"). */
    public static final DeferredItem<Item> SILVER_INGOT = ITEMS.registerSimpleItem("silver_ingot");

    public static final DeferredItem<ElixirItem> ELIXIR_OF_CLEAR_SIGHT = ITEMS.register("elixir_of_clear_sight",
            () -> new ElixirItem(new Item.Properties().stacksTo(16), () -> MobEffects.NIGHT_VISION, 20 * 180));
    public static final DeferredItem<ElixirItem> ELIXIR_OF_FEATHERFALL = ITEMS.register("elixir_of_featherfall",
            () -> new ElixirItem(new Item.Properties().stacksTo(16), () -> MobEffects.SLOW_FALLING, 20 * 90));

    private ModItems() {
    }
}
