package com.eclipsebkb.arcanamod.client;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.client.flywheel.SigilWheelVisual;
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
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SIGIL_WHEEL.get(), SigilWheelRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CELESTIAL_ARRAY.get(), CelestialArrayRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ALEMBIC.get(), AlembicRenderer::new);
    }

    private static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.MOTE.get(), MoteParticle.Provider::new);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            SimpleBlockEntityVisualizer.builder(ModBlockEntities.SIGIL_WHEEL.get())
                    .factory(SigilWheelVisual::new)
                    .skipVanillaRender(be -> true)
                    .apply();
            PonderIndex.addPlugin(new ArcanaPonderPlugin());
        });
    }
}
