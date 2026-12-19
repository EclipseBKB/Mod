package com.eclipsebkb.arcanamod.client.flywheel;

import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.block.entity.ChimeBlockEntity;
import com.eclipsebkb.arcanamod.client.ModPartials;
import com.eclipsebkb.arcanamod.client.render.RenderUtil;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;

import java.util.function.Consumer;

/** Instanced hanging chime, swung each frame. The housing is the static block model. */
public class ChimeVisual extends AbstractBlockEntityVisual<ChimeBlockEntity> implements SimpleDynamicVisual {
    private TransformedInstance chime;
    private Pitch pitch;

    public ChimeVisual(VisualizationContext ctx, ChimeBlockEntity be, float partialTick) {
        super(ctx, be, partialTick);
        pitch = be.getPitch();
        chime = create(pitch);
        pose(partialTick);
        updateLight(partialTick);
    }

    private TransformedInstance create(Pitch p) {
        return instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(ModPartials.CHIME[p.ordinal()])).createInstance();
    }

    @Override
    public void beginFrame(DynamicVisual.Context ctx) {
        Pitch now = blockEntity.getPitch();
        if (now != pitch) {
            // Retuned: swap in the chime of the new length.
            chime.delete();
            pitch = now;
            chime = create(pitch);
            relight(chime);
        }
        pose(ctx.partialTick());
    }

    private void pose(float partialTick) {
        chime.setIdentityTransform().translate(getVisualPosition())
                .translate(0.5f, RenderUtil.CHIME_PIVOT_Y, 0.5f)
                .rotate(RenderUtil.chimeSwing(blockEntity.getStrikeSide(), blockEntity.getSwing(partialTick)))
                .translate(-0.5f, -RenderUtil.CHIME_PIVOT_Y, -0.5f);
        chime.setChanged();
    }

    @Override
    public void updateLight(float partialTick) {
        relight(chime);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(chime);
    }

    @Override
    protected void _delete() {
        chime.delete();
    }
}
