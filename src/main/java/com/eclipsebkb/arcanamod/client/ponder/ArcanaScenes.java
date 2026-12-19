package com.eclipsebkb.arcanamod.client.ponder;

import com.eclipsebkb.arcanamod.arcana.ArcanaSnapshot;
import com.eclipsebkb.arcanamod.arcana.NetworkState;
import com.eclipsebkb.arcanamod.block.entity.ArcanaBlockEntity;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

/** Scene layouts live in assets/arcanamod/ponder/*.nbt (structure files). */
final class ArcanaScenes {
    private ArcanaScenes() {
    }

    /** One array, two conduits, a sigil wheel and an alembic, along x on a 5x5 plate. */
    static void network(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("arcana_network", "Catching and spending Arcana");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos array = util.grid().at(0, 1, 2);
        BlockPos conduit = util.grid().at(1, 1, 2);
        BlockPos wheel = util.grid().at(3, 1, 2);
        BlockPos alembic = util.grid().at(4, 1, 2);
        Selection all = util.select().fromTo(0, 1, 2, 4, 1, 2);

        scene.world().showSection(util.select().position(array), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(70).text("A celestial array catches Arcana from the sun by day and the moon by night. It needs open sky.")
                .pointAt(util.vector().topOf(array)).placeNearTarget().attachKeyFrame();
        scene.idle(80);

        scene.world().showSection(util.select().fromTo(1, 1, 2, 2, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(60).text("Silver conduits carry the current in a straight line.")
                .pointAt(util.vector().centerOf(conduit)).placeNearTarget().attachKeyFrame();
        scene.idle(70);

        scene.world().showSection(util.select().position(wheel), Direction.DOWN);
        scene.world().showSection(util.select().position(alembic), Direction.DOWN);
        scene.idle(10);
        setState(scene, all, new ArcanaSnapshot(NetworkState.WORKING, 0, 64, 16, 1));
        scene.overlay().showText(80).text("The alembic draws 16 Ar for as long as it is connected. Nothing is stored: the current exists only while sources run.")
                .pointAt(util.vector().topOf(alembic)).placeNearTarget().attachKeyFrame();
        scene.idle(90);
        scene.overlay().showText(70).text("Sigil wheels spin faster the more of the network's capacity is in use.")
                .pointAt(util.vector().centerOf(wheel)).placeNearTarget();
        scene.idle(80);

        setState(scene, all, new ArcanaSnapshot(NetworkState.OVERDRAWN, 1, 64, 80, 0.8f));
        scene.overlay().showText(90).colored(PonderPalette.RED)
                .text("Draw more than the sources give and the veil thins: machines slow, wheels stutter and the light dims.")
                .pointAt(util.vector().centerOf(wheel)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
        scene.markAsFinished();
    }

    private static void setState(SceneBuilder scene, Selection selection, ArcanaSnapshot snapshot) {
        scene.world().modifyBlockEntityNBT(selection, ArcanaBlockEntity.class, tag -> {
            CompoundTag net = new CompoundTag();
            snapshot.write(net);
            tag.put("Arcana", net);
        });
    }
}
