package com.eclipsebkb.arcanamod.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

import java.util.List;

/** The alembic's reagent slots, as seen by recipes. */
public record AlembicInput(List<ItemStack> reagents) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return reagents.get(index);
    }

    @Override
    public int size() {
        return reagents.size();
    }
}
