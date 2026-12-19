package com.eclipsebkb.arcanamod.client.flywheel;

import com.eclipsebkb.arcanamod.block.SigilWheelBlock;
import com.eclipsebkb.arcanamod.block.entity.SigilWheelBlockEntity;
import com.eclipsebkb.arcanamod.client.ModPartials;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.core.Direction;

import java.util.function.Consumer;

/**
 * Instanced sigil wheel: one GPU instance per wheel, re-posed each frame. This is what keeps hundreds of
 * spinning wheels cheap on a busy server, the same approach Create takes with its cogwheels.
 */
public class SigilWheelVisual extends AbstractBlockEntityVisual<SigilWheelBlockEntity> implements SimpleDynamicVisual {
    private final TransformedInstance wheel;
    private final Direction.Axis axis;

    public SigilWheelVisual(VisualizationContext ctx, SigilWheelBlockEntity be, float partialTick) {
        super(ctx, be, partialTick);
        axis = blockState.getValue(SigilWheelBlock.AXIS);
        wheel = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(ModPartials.SIGIL_WHEEL)).createInstance();
        pose(partialTick);
        updateLight(partialTick);
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        pose(ctx.partialTick());
    }

    private void pose(float partialTick) {
        wheel.setIdentityTransform().translate(getVisualPosition()).center();
        switch (axis) {
            case X -> wheel.rotate(Axis.ZP.rotationDegrees(90));
            case Z -> wheel.rotate(Axis.XP.rotationDegrees(90));
            default -> {
            }
        }
        wheel.rotate(Axis.YP.rotationDegrees(blockEntity.getAngle(partialTick))).uncenter();
        float f = blockEntity.getFlicker();
        wheel.color(f, f, f);
        wheel.setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(wheel);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(wheel);
    }

    @Override
    protected void _delete() {
        wheel.delete();
    }
}
