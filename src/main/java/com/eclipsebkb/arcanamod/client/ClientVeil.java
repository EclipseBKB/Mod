package com.eclipsebkb.arcanamod.client;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.arcana.VeilTracker;
import com.eclipsebkb.arcanamod.registry.ModParticles;
import com.eclipsebkb.arcanamod.registry.ModSounds;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Client-side veil effects near overdrawn networks (design doc: "Overdraw thins the veil"):
 * <ul>
 *     <li>every stage: a screen-edge vignette that deepens as overdraw rises;</li>
 *     <li>stage 2: whispers, and ghostly shapes at the edge of vision (sigil wheels also flicker);</li>
 *     <li>stage 3: spirits manifest and drift around the network until load drops.</li>
 * </ul>
 * Nothing here runs on the server or touches the world: veil effects frighten but never break blocks, take items
 * or undo progress.
 */
public final class ClientVeil {
    /** How close a player must be to an overdrawn part to feel the veil thin. */
    private static final double RANGE = 20;
    private static final ResourceLocation VIGNETTE = ResourceLocation.withDefaultNamespace("textures/misc/vignette.png");
    private static final float[] VIGNETTE_BY_STAGE = {0f, 0.35f, 0.6f, 0.85f};

    private static float vignette;
    private static float prevVignette;
    private static int nextWhisper = 60;

    private ClientVeil() {
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        prevVignette = vignette;
        if (level == null || player == null || mc.isPaused()) {
            vignette = Mth.lerp(0.1f, vignette, 0f);
            return;
        }

        Vec3 eye = player.getEyePosition();
        int stage = 0;
        List<BlockPos> near = new ArrayList<>();
        for (Map.Entry<BlockPos, Integer> e : VeilTracker.stages().entrySet()) {
            if (e.getKey().getCenter().distanceToSqr(eye) > RANGE * RANGE) continue;
            near.add(e.getKey());
            stage = Math.max(stage, e.getValue());
        }
        vignette = Mth.lerp(0.04f, vignette, VIGNETTE_BY_STAGE[Math.min(3, stage)]);
        if (stage < 2 || near.isEmpty()) return;

        RandomSource random = level.random;
        BlockPos anchor = near.get(random.nextInt(near.size()));

        // Stage 2+: whispers from somewhere around the network.
        if (--nextWhisper <= 0) {
            nextWhisper = (stage >= 3 ? 50 : 90) + random.nextInt(100);
            level.playLocalSound(anchor.getX() + random.nextInt(9) - 4, anchor.getY() + 1, anchor.getZ() + random.nextInt(9) - 4,
                    ModSounds.VEIL_WHISPER.get(), SoundSource.AMBIENT, 0.45f, 0.7f + random.nextFloat() * 0.3f, false);
        }

        // Stage 2+: a shape at the edge of vision, off to one side of where the player is looking.
        if (random.nextFloat() < (stage >= 3 ? 0.04f : 0.025f)) {
            float yaw = player.getYRot() + (random.nextBoolean() ? 1 : -1) * (65 + random.nextFloat() * 30);
            double dist = 5 + random.nextDouble() * 5;
            double rad = Math.toRadians(yaw);
            double x = eye.x - Math.sin(rad) * dist;
            double z = eye.z + Math.cos(rad) * dist;
            double y = eye.y - 0.4 + random.nextDouble() * 0.8;
            level.addParticle(ModParticles.SHADE.get(), x, y, z, 0, 0, 0);
        }

        // Stage 3: spirits manifest near the network.
        if (stage >= 3 && random.nextFloat() < 0.03f) {
            level.addParticle(ModParticles.VEIL_SPIRIT.get(), anchor.getX() + 0.5, anchor.getY() + 1.2, anchor.getZ() + 0.5, 0, 0, 0);
            if (random.nextFloat() < 0.3f) {
                level.playLocalSound(anchor.getX() + 0.5, anchor.getY() + 1.5, anchor.getZ() + 0.5,
                        ModSounds.VEIL_SPIRIT.get(), SoundSource.AMBIENT, 0.5f, 0.6f + random.nextFloat() * 0.2f, false);
            }
        }
    }

    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) VeilTracker.clear();
    }

    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, ArcanaMod.id("veil_vignette"), ClientVeil::renderVignette);
    }

    /** Darkens the screen edges the same way vanilla's vignette does, scaled by how thin the veil is. */
    private static void renderVignette(GuiGraphics graphics, DeltaTracker delta) {
        float strength = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), prevVignette, vignette);
        if (strength < 0.01f) return;
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        // A faint violet cast, the spirit accent from the design doc's palette.
        graphics.setColor(strength * 0.9f, strength, strength * 0.8f, 1f);
        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        graphics.blit(VIGNETTE, 0, 0, -90, 0f, 0f, w, h, w, h);
        graphics.setColor(1f, 1f, 1f, 1f);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
