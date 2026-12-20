package com.eclipsebkb.arcanamod;

import com.eclipsebkb.arcanamod.arcana.ArcanaNetworkManager;
import com.eclipsebkb.arcanamod.gametest.ArcanaGameTests;
import com.eclipsebkb.arcanamod.registry.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Entry point. The mod id and name are placeholders while the working name is open; see RENAMING.md.
 */
@Mod(ArcanaMod.MOD_ID)
public class ArcanaMod {
    public static final String MOD_ID = "arcanamod";

    public ArcanaMod(IEventBus modBus) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModRecipes.TYPES.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModParticles.PARTICLES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(ArcanaMod::registerCapabilities);
        modBus.addListener(ArcanaMod::registerGameTests);

        NeoForge.EVENT_BUS.addListener(ArcanaMod::onLevelTick);
        NeoForge.EVENT_BUS.addListener(ArcanaMod::onLevelUnload);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.ALEMBIC.get(),
                (be, side) -> be.getAutomationHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.CRUCIBLE.get(),
                (be, side) -> be.getAutomationHandler());
    }

    private static void registerGameTests(RegisterGameTestsEvent event) {
        event.register(ArcanaGameTests.class);
    }

    private static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) ArcanaNetworkManager.tickLevel(level);
    }

    private static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel level) ArcanaNetworkManager.unload(level);
    }
}
