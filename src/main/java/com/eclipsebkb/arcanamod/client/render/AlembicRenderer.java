package com.eclipsebkb.arcanamod.client.render;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.block.entity.AlembicBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

/**
 * GeckoLib renderer for the alembic. Reads geo/block/alembic.geo.json, animations/block/alembic.animation.json
 * and textures/block/alembic.png.
 */
public class AlembicRenderer extends GeoBlockRenderer<AlembicBlockEntity> {
    public AlembicRenderer(BlockEntityRendererProvider.Context ctx) {
        super(new DefaultedBlockGeoModel<>(ArcanaMod.id("alembic")));
    }
}
