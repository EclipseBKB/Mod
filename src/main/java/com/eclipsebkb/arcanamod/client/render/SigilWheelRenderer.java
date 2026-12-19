package com.eclipsebkb.arcanamod.client.render;

import com.eclipsebkb.arcanamod.block.SigilWheelBlock;
import com.eclipsebkb.arcanamod.block.entity.SigilWheelBlockEntity;
import com.eclipsebkb.arcanamod.client.ModPartials;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Fallback renderer for the spinning wheel, used when Flywheel visualization is off.
 * With Flywheel active, {@link com.eclipsebkb.arcanamod.client.flywheel.SigilWheelVisual} draws it instead.
 */
public class SigilWheelRenderer implements BlockEntityRenderer<SigilWheelBlockEntity> {
    public SigilWheelRenderer(BlockEntityRendererProvider.Context ctx) {
    }

    @Override
    public void render(SigilWheelBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        RenderUtil.orientAndSpin(pose, be.getBlockState().getValue(SigilWheelBlock.AXIS), be.getAngle(partialTick));
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(),
                buffers.getBuffer(RenderType.cutout()), be.getBlockState(), ModPartials.SIGIL_WHEEL.get(),
                be.getFlicker(), be.getFlicker(), be.getFlicker(), light, overlay);
        pose.popPose();
    }
}
