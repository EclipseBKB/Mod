package com.eclipsebkb.arcanamod.client;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.client.flywheel.ChimeVisual;
import com.eclipsebkb.arcanamod.client.flywheel.SigilWheelVisual;
import com.eclipsebkb.arcanamod.client.particle.ShadeParticle;
import com.eclipsebkb.arcanamod.client.particle.VeilSpiritParticle;
import com.eclipsebkb.arcanamod.client.render.ChimeRenderer;
import net.neoforged.neoforge.common.NeoForge;
import com.eclipsebkb.arcanamod.client.particle.MoteParticle;
import com.eclipsebkb.arcanamod.client.ponder.ArcanaPonderPlugin;
import com.eclipsebkb.arcanamod.client.render.AlembicRenderer;
import com.eclipsebkb.arcanamod.client.render.CelestialArrayRenderer;
import com.eclipsebkb.arcanamod.client.render.SigilWheelRenderer;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import com.eclipsebkb.arcanamod.registry.ModParticles;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

@Mod(value = ArcanaMod.MOD_ID, dist = Dist.CLIENT)
public class ArcanaModClient {
    public ArcanaModClient(IEventBus modBus) {
        ModPartials.init();
        modBus.addListener(ArcanaModClient::registerRenderers);
        modBus.addListener(ArcanaModClient::registerParticles);
        modBus.addListener(ArcanaModClient::clientSetup);
        modBus.addListener(ClientVeil::registerLayers);
        NeoForge.EVENT_BUS.addListener(ClientVeil::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientVeil::onLevelUnload);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SIGIL_WHEEL.get(), SigilWheelRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CELESTIAL_ARRAY.get(), CelestialArrayRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ALEMBIC.get(), AlembicRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CHIME.get(), ChimeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CRUCIBLE.get(), com.eclipsebkb.arcanamod.client.render.CrucibleRenderer::new);
    }

    private static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.MOTE.get(), MoteParticle.Provider::new);
        event.registerSpriteSet(ModParticles.SHADE.get(), ShadeParticle.Provider::new);
        event.registerSpriteSet(ModParticles.VEIL_SPIRIT.get(), VeilSpiritParticle.Provider::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(ModBlockEntities.SIGIL_WHEEL.get())
                    .factory(SigilWheelVisual::new)
                    .skipVanillaRender(be -> true)
                    .apply();
            SimpleBlockEntityVisualizer.builder(ModBlockEntities.CHIME.get())
                    .factory(ChimeVisual::new)
                    .skipVanillaRender(be -> true)
                    .apply();
            PonderIndex.addPlugin(new ArcanaPonderPlugin());
        });
    }
}
