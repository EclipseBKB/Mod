package com.eclipsebkb.arcanamod.client.ponder;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.registry.ModBlocks;
import com.eclipsebkb.arcanamod.registry.ModItems;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/**
 * Grimoire scenes. Ponder's "hold W to ponder" is a stand-in for the grimoire replaying something the player
 * has already seen work; gating scenes behind discovery comes later.
 */
public class ArcanaPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return ArcanaMod.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemLike> h = helper.withKeyFunction(i -> BuiltInRegistries.ITEM.getKey(i.asItem()));
        h.forComponents(ModBlocks.CELESTIAL_ARRAY.get(), ModBlocks.CHIME.get(), ModBlocks.SILVER_CONDUIT.get(),
                        ModBlocks.SIGIL_WHEEL.get(), ModBlocks.ALEMBIC.get())
                .addStoryBoard("arcana_network", ArcanaScenes::network);
        h.forComponents(ModBlocks.CHIME.get(), ModItems.TUNING_FORK.get(), ModItems.FELT_DAMPER.get(), ModBlocks.CELESTIAL_ARRAY.get())
                .addStoryBoard("chimes", ArcanaScenes::chimes);
    }
}
