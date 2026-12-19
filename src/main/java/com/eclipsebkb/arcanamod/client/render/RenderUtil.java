package com.eclipsebkb.arcanamod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;

final class RenderUtil {
    private RenderUtil() {
    }

    /**
     * Rotates a model authored spinning about Y so that it spins about {@code axis}, around the block centre.
     */
    static void orientAndSpin(PoseStack pose, Direction.Axis axis, float degrees) {
        pose.translate(0.5, 0.5, 0.5);
        switch (axis) {
            case X -> pose.mulPose(Axis.ZP.rotationDegrees(90));
            case Z -> pose.mulPose(Axis.XP.rotationDegrees(90));
            default -> {
            }
        }
        pose.mulPose(Axis.YP.rotationDegrees(degrees));
        pose.translate(-0.5, -0.5, -0.5);
    }
}
