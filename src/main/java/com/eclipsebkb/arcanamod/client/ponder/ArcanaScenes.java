package com.eclipsebkb.arcanamod.client.ponder;

import com.eclipsebkb.arcanamod.arcana.ArcanaSnapshot;
import com.eclipsebkb.arcanamod.arcana.NetworkState;
import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.block.ChimeBlock;
import com.eclipsebkb.arcanamod.block.entity.ArcanaBlockEntity;
import com.eclipsebkb.arcanamod.registry.ModItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Scene layouts live in assets/arcanamod/ponder/*.nbt (structure files). */
final class ArcanaScenes {
    private ArcanaScenes() {
    }

    /** Array, chime, conduit, sigil wheel and alembic, along x on a 5x5 plate. */
    static void network(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("arcana_network", "Catching and spending Arcana");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos array = util.grid().at(0, 1, 2);
        BlockPos chime = util.grid().at(1, 1, 2);
        BlockPos conduit = util.grid().at(2, 1, 2);
        BlockPos wheel = util.grid().at(3, 1, 2);
        BlockPos alembic = util.grid().at(4, 1, 2);
        Selection all = util.select().fromTo(0, 1, 2, 4, 1, 2);
        setState(scene, all, ArcanaSnapshot.DORMANT);

        scene.world().showSection(util.select().position(array), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(80).text("A celestial array catches a vibration from the sun by day and the moon by night. It needs open sky, and on its own it does nothing.")
                .pointAt(util.vector().topOf(array)).placeNearTarget().attachKeyFrame();
        scene.idle(90);

        scene.world().showSection(util.select().position(chime), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(conduit), Direction.DOWN);
        scene.idle(10);
        setState(scene, util.select().fromTo(0, 1, 2, 2, 1, 2), new ArcanaSnapshot(NetworkState.IDLE, 0, 64, 0, 1));
        scene.overlay().showText(80).text("A chime beside it turns that vibration into Arcana. Silver conduits carry the current on in a straight line.")
                .pointAt(util.vector().centerOf(chime)).placeNearTarget().attachKeyFrame();
        scene.idle(90);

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
                .text("Draw more than the sources give and the veil thins: machines slow, wheels stutter, the light dims and the chimes sag flat.")
                .pointAt(util.vector().centerOf(wheel)).placeNearTarget().attachKeyFrame();
        scene.idle(100);
        setState(scene, all, new ArcanaSnapshot(NetworkState.OVERDRAWN, 2, 64, 88, 0.5f));
        scene.overlay().showText(90).colored(PonderPalette.RED)
                .text("Push further and whispers begin. Further still, and spirits gather until the load drops. They frighten, but never harm the build.")
                .pointAt(util.vector().centerOf(chime)).placeNearTarget();
        scene.idle(100);
        scene.markAsFinished();
    }

    /** Array, middle C chime, high C chime, conduit and alembic. */
    static void chimes(SceneBuilder scene, SceneBuildingUtil util) {
        scene.title("chimes", "Chimes and pitch");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);

        BlockPos array = util.grid().at(0, 1, 2);
        BlockPos first = util.grid().at(1, 1, 2);
        BlockPos second = util.grid().at(2, 1, 2);
        BlockPos alembic = util.grid().at(4, 1, 2);
        Selection all = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection downstream = util.select().fromTo(2, 1, 2, 4, 1, 2);
        setState(scene, all, ArcanaSnapshot.DORMANT);

        scene.world().showSection(util.select().fromTo(0, 1, 2, 1, 1, 2), Direction.DOWN);
        scene.idle(10);
        setState(scene, util.select().fromTo(0, 1, 2, 1, 1, 2), new ArcanaSnapshot(NetworkState.IDLE, 0, 64, 0, 1));
        scene.overlay().showText(90).text("Each source hums at its own favoured note. A chime tuned to that note catches its vibration best; any other still works, just less well.")
                .pointAt(util.vector().centerOf(first)).placeNearTarget().attachKeyFrame();
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(first), Pointing.DOWN, 40).rightClick()
                .withItem(new ItemStack(ModItems.TUNING_FORK.get()));
        scene.idle(10);
        scene.world().modifyBlock(first, s -> s.setValue(ChimeBlock.PITCH, Pitch.HIGH_G), false);
        scene.idle(15);
        scene.world().modifyBlock(first, s -> s.setValue(ChimeBlock.PITCH, Pitch.MIDDLE_C), false);
        scene.overlay().showText(60).text("Strike a chime with a tuning fork to change its pitch.")
                .pointAt(util.vector().centerOf(first)).placeNearTarget();
        scene.idle(70);

        scene.world().showSection(downstream, Direction.DOWN);
        scene.idle(10);
        setIntensity(scene, downstream, 2f);
        setState(scene, all, new ArcanaSnapshot(NetworkState.WORKING, 0, 64, 32, 1));
        scene.overlay().showText(100).text("A chime drives the chime beside it. Driving one an octave higher doubles the intensity: machines work twice as fast, and draw twice as much.")
                .pointAt(util.vector().centerOf(second)).placeNearTarget().attachKeyFrame();
        scene.idle(110);

        scene.overlay().showText(80).colored(PonderPalette.RED)
                .text("If two paths reach a part at different intensities, the chimes fall out of tune and the network will not run.")
                .pointAt(util.vector().topOf(alembic)).placeNearTarget();
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(second), Pointing.DOWN, 40).rightClick()
                .withItem(new ItemStack(ModItems.FELT_DAMPER.get()));
        scene.idle(10);
        scene.world().modifyBlock(second, s -> s.setValue(ChimeBlock.DAMPED, true), false);
        scene.overlay().showText(70).text("A felt damper silences a chime without breaking the network.")
                .pointAt(util.vector().centerOf(second)).placeNearTarget().attachKeyFrame();
        scene.idle(80);
        scene.markAsFinished();
    }

    private static void setState(SceneBuilder scene, Selection selection, ArcanaSnapshot snapshot) {
        scene.world().modifyBlockEntityNBT(selection, ArcanaBlockEntity.class, tag -> {
            CompoundTag net = new CompoundTag();
            snapshot.write(net);
            tag.put("Arcana", net);
        });
    }

    private static void setIntensity(SceneBuilder scene, Selection selection, float intensity) {
        scene.world().modifyBlockEntityNBT(selection, ArcanaBlockEntity.class, tag -> tag.putFloat("Intensity", intensity));
    }
}
