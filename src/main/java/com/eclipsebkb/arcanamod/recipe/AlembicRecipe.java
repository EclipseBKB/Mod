package com.eclipsebkb.arcanamod.recipe;

import com.eclipsebkb.arcanamod.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Shapeless alembic recipe: one of each listed reagent becomes the result after {@code time} ticks at full speed.
 * <pre>{"type": "arcanamod:alembic", "ingredients": [...], "result": {"id": "..."}, "time": 200}</pre>
 */
public record AlembicRecipe(NonNullList<Ingredient> ingredients, ItemStack result, int time) implements Recipe<AlembicInput> {
    public static final int MAX_INGREDIENTS = 3;
    public static final int DEFAULT_TIME = 200; // 10 s, draft spec

    @Override
    public boolean matches(AlembicInput input, Level level) {
        return match(input) != null;
    }

    /**
     * Returns, for each ingredient, the input slot it uses, or null when the inputs do not match.
     * Every non-empty slot must be used: stray reagents block the recipe, like a wrong reagent in a rite.
     */
    public int[] match(AlembicInput input) {
        List<Integer> filled = new ArrayList<>();
        for (int i = 0; i < input.size(); i++) if (!input.getItem(i).isEmpty()) filled.add(i);
        if (filled.size() != ingredients.size()) return null;
        int[] used = new int[ingredients.size()];
        return assign(input, filled, 0, used, new boolean[input.size()]) ? used : null;
    }

    private boolean assign(AlembicInput input, List<Integer> filled, int ing, int[] used, boolean[] taken) {
        if (ing == ingredients.size()) return true;
        for (int slot : filled) {
            if (taken[slot] || !ingredients.get(ing).test(input.getItem(slot))) continue;
            taken[slot] = true;
            used[ing] = slot;
            if (assign(input, filled, ing + 1, used, taken)) return true;
            taken[slot] = false;
        }
        return false;
    }

    @Override
    public ItemStack assemble(AlembicInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public boolean isSpecial() {
        return true; // keeps it out of the vanilla recipe book
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ALEMBIC_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.ALEMBIC_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<AlembicRecipe> {
        private static final MapCodec<AlembicRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Ingredient.CODEC_NONEMPTY.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients")
                        .xmap(list -> NonNullList.of(Ingredient.EMPTY, list.toArray(Ingredient[]::new)), list -> list)
                        .forGetter(AlembicRecipe::ingredients),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AlembicRecipe::result),
                Codec.intRange(1, 72000).optionalFieldOf("time", DEFAULT_TIME).forGetter(AlembicRecipe::time)
        ).apply(i, AlembicRecipe::new));

        private static final StreamCodec<RegistryFriendlyByteBuf, AlembicRecipe> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list(MAX_INGREDIENTS))
                        .map(list -> NonNullList.of(Ingredient.EMPTY, list.toArray(Ingredient[]::new)), list -> list),
                AlembicRecipe::ingredients,
                ItemStack.STREAM_CODEC, AlembicRecipe::result,
                ByteBufCodecs.VAR_INT, AlembicRecipe::time,
                AlembicRecipe::new);

        @Override
        public MapCodec<AlembicRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AlembicRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
