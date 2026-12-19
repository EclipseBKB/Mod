package com.eclipsebkb.arcanamod.gametest;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.arcana.ArcanaNetwork;
import com.eclipsebkb.arcanamod.arcana.ArcanaNetworkManager;
import com.eclipsebkb.arcanamod.arcana.NetworkState;
import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.block.ChimeBlock;
import com.eclipsebkb.arcanamod.block.SilverConduitBlock;
import com.eclipsebkb.arcanamod.block.entity.AlembicBlockEntity;
import com.eclipsebkb.arcanamod.block.entity.ArcanaBlockEntity;
import com.eclipsebkb.arcanamod.block.entity.CelestialArrayBlockEntity;
import com.eclipsebkb.arcanamod.block.entity.ChimeBlockEntity;
import com.eclipsebkb.arcanamod.registry.ModBlocks;
import com.eclipsebkb.arcanamod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-world tests for the Arcana network. Run with {@code ./gradlew runGameTestServer}.
 * Each test builds on an empty 9x3x3 plate under open sky at midday, so one celestial array with a chime on its
 * favoured note gives 64 Ar.
 */
@GameTestHolder(ArcanaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class ArcanaGameTests {
    private static final String PLATE = "plate";

    private static final BlockPos ARRAY = new BlockPos(0, 1, 1);
    private static final BlockPos CHIME = new BlockPos(1, 1, 1);

    private static void midday(GameTestHelper h) {
        h.getLevel().setDayTime(6000);
        h.getLevel().setWeatherParameters(6000, 0, false, false);
    }

    private static Pitch favoured(GameTestHelper h) {
        h.setBlock(ARRAY, ModBlocks.CELESTIAL_ARRAY.get().defaultBlockState());
        return ((CelestialArrayBlockEntity) h.getBlockEntity(ARRAY)).getFavouredPitch();
    }

    private static BlockState chime(Pitch pitch) {
        return ModBlocks.CHIME.get().defaultBlockState().setValue(ChimeBlock.PITCH, pitch);
    }

    private static BlockState conduit() {
        return ModBlocks.SILVER_CONDUIT.get().defaultBlockState().setValue(SilverConduitBlock.AXIS, Direction.Axis.X);
    }

    /**
     * Array at x=0, a chime on its favoured note at x=1, then conduits, then {@code alembics} alembics in a row.
     * Returns the x of the first alembic.
     */
    private static int build(GameTestHelper h, int conduits, int alembics) {
        midday(h);
        Pitch fav = favoured(h);
        h.setBlock(CHIME, chime(fav));
        int x = 2;
        for (int i = 0; i < conduits; i++, x++) h.setBlock(new BlockPos(x, 1, 1), conduit());
        int first = x;
        for (int i = 0; i < alembics; i++, x++) h.setBlock(new BlockPos(x, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        return first;
    }

    private static ArcanaNetwork networkAt(GameTestHelper h, BlockPos rel) {
        return ArcanaNetworkManager.get(h.getLevel()).networkAt(h.absolutePos(rel));
    }

    private static ArcanaBlockEntity part(GameTestHelper h, BlockPos rel) {
        return h.getBlockEntity(rel) instanceof ArcanaBlockEntity be ? be : null;
    }

    @GameTest(template = PLATE)
    public static void networkFormsAndCarriesLoad(GameTestHelper h) {
        int a = build(h, 2, 1);
        BlockPos alembic = new BlockPos(a, 1, 1);
        h.succeedWhen(() -> {
            ArcanaNetwork net = networkAt(h, ARRAY);
            h.assertTrue(net != null && net.size() == 5, "expected one network of 5 parts");
            h.assertTrue(networkAt(h, alembic) == net, "alembic should share the array's network");
            var s = part(h, alembic).getSnapshot();
            h.assertTrue(s.state() == NetworkState.WORKING, "expected Working, got " + s.state());
            h.assertTrue(s.capacity() == 64 && s.load() == 16, "expected 16 / 64 Ar, got " + s.load() + " / " + s.capacity());
        });
    }

    @GameTest(template = PLATE)
    public static void breakingAConduitSplitsTheNetwork(GameTestHelper h) {
        int a = build(h, 2, 1);
        BlockPos alembic = new BlockPos(a, 1, 1);
        h.runAfterDelay(5, () -> h.setBlock(new BlockPos(2, 1, 1), Blocks.AIR.defaultBlockState()));
        h.runAfterDelay(10, () -> h.succeedWhen(() -> {
            h.assertTrue(networkAt(h, ARRAY) != networkAt(h, alembic), "network should have split");
            var s = part(h, alembic).getSnapshot();
            h.assertTrue(s.state() == NetworkState.DORMANT, "cut-off alembic should be Dormant, got " + s.state());
        }));
    }

    @GameTest(template = PLATE, timeoutTicks = 200)
    public static void fourAlembicsRunFiveOverdraw(GameTestHelper h) {
        int a = build(h, 0, 4);
        BlockPos first = new BlockPos(a, 1, 1);
        h.runAfterDelay(60, () -> {
            var s = part(h, first).getSnapshot();
            h.assertTrue(s.stage() == 0 && s.load() == 64, "4 alembics on one array should not overdraw (load " + s.load() + ")");
            h.setBlock(new BlockPos(a + 4, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        });
        // Stage 1 starts only after the 2 s debounce.
        h.runAfterDelay(70, () -> h.assertTrue(part(h, first).getSnapshot().stage() == 0, "stage 1 should wait for the debounce"));
        h.runAfterDelay(110, () -> h.succeedWhen(() -> {
            var s = part(h, first).getSnapshot();
            h.assertTrue(s.stage() == 1, "expected stage 1 overdraw, got stage " + s.stage());
            h.assertTrue(Math.abs(s.speed() - 64f / 80f) < 0.01f, "devices should run at capacity / load, got " + s.speed());
        }));
    }

    @GameTest(template = PLATE, timeoutTicks = 400)
    public static void alembicBrewsAnElixir(GameTestHelper h) {
        int a = build(h, 1, 1);
        BlockPos alembicPos = new BlockPos(a, 1, 1);
        h.runAfterDelay(2, () -> {
            AlembicBlockEntity alembic = (AlembicBlockEntity) h.getBlockEntity(alembicPos);
            alembic.insertReagent(new ItemStack(Items.GLASS_BOTTLE));
            alembic.insertReagent(new ItemStack(Items.GLOW_BERRIES));
            alembic.insertReagent(new ItemStack(Items.AMETHYST_SHARD));
        });
        h.succeedWhen(() -> {
            AlembicBlockEntity alembic = (AlembicBlockEntity) h.getBlockEntity(alembicPos);
            ItemStack out = alembic.getAutomationHandler().getStackInSlot(AlembicBlockEntity.OUTPUT_SLOT);
            h.assertTrue(out.is(ModItems.ELIXIR_OF_CLEAR_SIGHT.get()), "expected an elixir of clear sight");
        });
    }

    @GameTest(template = PLATE)
    public static void arrayUnderARoofGivesNothing(GameTestHelper h) {
        int a = build(h, 1, 1);
        h.setBlock(ARRAY.above(), Blocks.STONE.defaultBlockState());
        h.runAfterDelay(30, () -> h.succeedWhen(() -> {
            var s = part(h, new BlockPos(a, 1, 1)).getSnapshot();
            h.assertTrue(s.state() == NetworkState.DORMANT && s.capacity() == 0, "a roofed array should give 0 Ar");
        }));
    }

    // --- chimes ------------------------------------------------------------------------------------------

    @GameTest(template = PLATE)
    public static void arrayWithoutAChimeGivesNothing(GameTestHelper h) {
        midday(h);
        favoured(h);
        h.setBlock(new BlockPos(1, 1, 1), conduit());
        h.setBlock(new BlockPos(2, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        h.runAfterDelay(30, () -> h.succeedWhen(() -> {
            var s = part(h, new BlockPos(2, 1, 1)).getSnapshot();
            h.assertTrue(s.state() == NetworkState.DORMANT && s.capacity() == 0,
                    "a source needs a chime beside it, got " + s.state() + " " + s.capacity());
        }));
    }

    @GameTest(template = PLATE)
    public static void offNoteChimeCatchesLess(GameTestHelper h) {
        midday(h);
        Pitch fav = favoured(h);
        // A middle note that is not the favoured one and not the same letter: always a 50% chime.
        Pitch off = fav == Pitch.MIDDLE_C ? Pitch.HIGH_G : Pitch.MIDDLE_C;
        h.setBlock(CHIME, chime(off));
        h.setBlock(new BlockPos(2, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        h.runAfterDelay(30, () -> h.succeedWhen(() -> {
            var s = part(h, new BlockPos(2, 1, 1)).getSnapshot();
            h.assertTrue(s.capacity() == 32, "an off-note chime should catch half (32 Ar), got " + s.capacity());
        }));
    }

    @GameTest(template = PLATE, timeoutTicks = 200)
    public static void steppingUpAChimeRaisesIntensityAndLoad(GameTestHelper h) {
        midday(h);
        Pitch fav = favoured(h);
        h.setBlock(CHIME, chime(fav));
        // Drive the chime an octave (or fifth) above the favoured one.
        Pitch up = switch (fav) {
            case LOW_G -> Pitch.HIGH_G;
            case MIDDLE_C -> Pitch.HIGH_C;
            default -> Pitch.HIGH_C;
        };
        double ratio = fav.ratioTo(up);
        h.setBlock(new BlockPos(2, 1, 1), chime(up));
        h.setBlock(new BlockPos(3, 1, 1), conduit());
        h.setBlock(new BlockPos(4, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        h.runAfterDelay(30, () -> h.succeedWhen(() -> {
            ArcanaBlockEntity alembic = part(h, new BlockPos(4, 1, 1));
            h.assertTrue(Math.abs(alembic.getIntensity() - ratio) < 1e-6, "expected " + ratio + "x, got " + alembic.getIntensity());
            var s = alembic.getSnapshot();
            h.assertTrue(Math.abs(s.load() - 16 * ratio) < 0.01, "load should be 16 Ar x intensity, got " + s.load());
        }));
    }

    @GameTest(template = PLATE)
    public static void retuningRebuildsTheNetwork(GameTestHelper h) {
        midday(h);
        Pitch fav = favoured(h);
        h.setBlock(CHIME, chime(fav));
        h.setBlock(new BlockPos(2, 1, 1), chime(fav));
        h.setBlock(new BlockPos(3, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        h.runAfterDelay(10, () -> ((ChimeBlockEntity) h.getBlockEntity(new BlockPos(2, 1, 1)))
                .retune(fav.next(p -> true, false)));
        h.runAfterDelay(20, () -> h.succeedWhen(() -> {
            ArcanaBlockEntity alembic = part(h, new BlockPos(3, 1, 1));
            double expected = fav.ratioTo(fav.next(p -> true, false));
            h.assertTrue(Math.abs(alembic.getIntensity() - expected) < 1e-6,
                    "retuned intensity should be " + expected + ", got " + alembic.getIntensity());
        }));
    }

    @GameTest(template = PLATE)
    public static void disagreeingChimesPutTheNetworkOutOfTune(GameTestHelper h) {
        midday(h);
        Pitch fav = favoured(h);
        Pitch up = fav == Pitch.MIDDLE_C ? Pitch.HIGH_C : Pitch.MIDDLE_C;
        // array | fav chime | other chime | array: the right array drives "other" at 1x, the left at another ratio.
        h.setBlock(CHIME, chime(fav));
        h.setBlock(new BlockPos(2, 1, 1), chime(up));
        h.setBlock(new BlockPos(3, 1, 1), ModBlocks.CELESTIAL_ARRAY.get().defaultBlockState());
        h.runAfterDelay(30, () -> h.succeedWhen(() -> {
            var s = part(h, CHIME).getSnapshot();
            h.assertTrue(s.discordant() && s.state() == NetworkState.DORMANT, "expected an out-of-tune, dormant network");
        }));
    }

    @GameTest(template = PLATE)
    public static void feltDamperKeepsTheNetworkRunning(GameTestHelper h) {
        int a = build(h, 0, 1);
        h.setBlock(CHIME, h.getBlockState(CHIME).setValue(ChimeBlock.DAMPED, true));
        h.runAfterDelay(30, () -> h.succeedWhen(() -> {
            var s = part(h, new BlockPos(a, 1, 1)).getSnapshot();
            h.assertTrue(s.state() == NetworkState.WORKING && s.capacity() == 64, "a damped chime still carries current");
        }));
    }

    @GameTest(template = PLATE)
    public static void tuningForkAndFeltDamperWorkOnAChime(GameTestHelper h) {
        midday(h);
        h.setBlock(CHIME, chime(Pitch.MIDDLE_C));
        var player = h.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.TUNING_FORK.get()));
        h.useBlock(CHIME, player);
        h.assertBlockProperty(CHIME, ChimeBlock.PITCH, Pitch.HIGH_G);
        h.useBlock(CHIME, player);
        // Survival players only know the three middle pitches, so high-middle G wraps to low-middle G.
        h.assertBlockProperty(CHIME, ChimeBlock.PITCH, Pitch.LOW_G);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.FELT_DAMPER.get(), 2));
        h.useBlock(CHIME, player);
        h.assertBlockProperty(CHIME, ChimeBlock.DAMPED, true);
        h.assertTrue(player.getMainHandItem().getCount() == 1, "the damper should be used up");
        h.succeed();
    }
}
