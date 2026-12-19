package com.eclipsebkb.arcanamod.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;

public final class RenderUtil {
    /** Where the chime hangs from inside its housing, in block units. */
    public static final float CHIME_PIVOT_Y = 14f / 16f;

    private RenderUtil() {
    }

    /**
     * Rotates a model authored spinning about Y so that it spins about {@code axis}, around the block centre.
     */
    /** Rotation that swings a hanging chime {@code degrees} towards {@code side} (horizontal). */
    public static org.joml.Quaternionf chimeSwing(Direction side, float degrees) {
        float rad = (float) Math.toRadians(degrees);
        return switch (side) {
            case EAST -> new org.joml.Quaternionf().rotationZ(rad);
            case WEST -> new org.joml.Quaternionf().rotationZ(-rad);
            case SOUTH -> new org.joml.Quaternionf().rotationX(-rad);
            default -> new org.joml.Quaternionf().rotationX(rad);
        };
    }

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
