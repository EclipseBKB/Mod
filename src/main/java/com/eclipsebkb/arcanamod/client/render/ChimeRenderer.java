package com.eclipsebkb.arcanamod.client.render;

import com.eclipsebkb.arcanamod.block.entity.ChimeBlockEntity;
import com.eclipsebkb.arcanamod.client.ModPartials;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Fallback renderer for the swinging chime (Flywheel off, and Ponder scenes).
 * With Flywheel active, {@link com.eclipsebkb.arcanamod.client.flywheel.ChimeVisual} draws it instead.
 */
public class ChimeRenderer implements BlockEntityRenderer<ChimeBlockEntity> {
    public ChimeRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(ChimeBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, RenderUtil.CHIME_PIVOT_Y, 0.5);
        pose.mulPose(RenderUtil.chimeSwing(be.getStrikeSide(), be.getSwing(partialTick)));
        pose.translate(-0.5, -RenderUtil.CHIME_PIVOT_Y, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(),
                buffers.getBuffer(RenderType.cutout()), be.getBlockState(), ModPartials.CHIME[be.getPitch().ordinal()].get(),
                1f, 1f, 1f, light, overlay);
        pose.popPose();
    }
}
