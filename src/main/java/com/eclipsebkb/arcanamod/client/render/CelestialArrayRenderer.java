package com.eclipsebkb.arcanamod.client.render;

import com.eclipsebkb.arcanamod.block.entity.CelestialArrayBlockEntity;
import com.eclipsebkb.arcanamod.client.ModPartials;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/** Turns the array's brass ring to follow the sun or moon across the sky (east to west). */
public class CelestialArrayRenderer implements BlockEntityRenderer<CelestialArrayBlockEntity> {
    public CelestialArrayRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(CelestialArrayBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        // The ring pivots on its stand, 10 px up, around the north-south axis like the sky itself.
        pose.translate(0.5, 10 / 16.0, 0.5);
        pose.mulPose(Axis.ZP.rotationDegrees(be.getRingAngle(partialTick)));
        pose.translate(-0.5, -10 / 16.0, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(),
                buffers.getBuffer(RenderType.cutout()), be.getBlockState(), ModPartials.CELESTIAL_RING.get(),
                1f, 1f, 1f, light, overlay);
        pose.popPose();
    }
}
