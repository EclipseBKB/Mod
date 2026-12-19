package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.recipe.AlembicRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ArcanaMod.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ArcanaMod.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<AlembicRecipe>> ALEMBIC_TYPE =
            TYPES.register("alembic", () -> RecipeType.simple(ArcanaMod.id("alembic")));
    public static final DeferredHolder<RecipeSerializer<?>, AlembicRecipe.Serializer> ALEMBIC_SERIALIZER =
            SERIALIZERS.register("alembic", AlembicRecipe.Serializer::new);

    private ModRecipes() {
    }
}
