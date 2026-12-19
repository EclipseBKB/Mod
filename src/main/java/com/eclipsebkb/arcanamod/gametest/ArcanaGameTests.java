package com.eclipsebkb.arcanamod.gametest;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.arcana.ArcanaNetwork;
import com.eclipsebkb.arcanamod.arcana.ArcanaNetworkManager;
import com.eclipsebkb.arcanamod.arcana.NetworkState;
import com.eclipsebkb.arcanamod.block.SilverConduitBlock;
import com.eclipsebkb.arcanamod.block.entity.AlembicBlockEntity;
import com.eclipsebkb.arcanamod.block.entity.ArcanaBlockEntity;
import com.eclipsebkb.arcanamod.registry.ModBlocks;
import com.eclipsebkb.arcanamod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * In-world tests for the Arcana network. Run with {@code ./gradlew runGameTestServer}.
 * Each test builds on an empty 9x3x3 plate under open sky at midday, so one celestial array gives 64 Ar.
 */
@GameTestHolder(ArcanaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class ArcanaGameTests {
    private static final String PLATE = "plate";

    private static final BlockPos ARRAY = new BlockPos(0, 1, 1);

    /** Array at x=0, conduits, then {@code alembics} alembics in a row (each connects to the next). */
    private static void build(GameTestHelper h, int conduits, int alembics) {
        h.getLevel().setDayTime(6000);
        h.getLevel().setWeatherParameters(6000, 0, false, false);
        h.setBlock(ARRAY, ModBlocks.CELESTIAL_ARRAY.get().defaultBlockState());
        int x = 1;
        for (int i = 0; i < conduits; i++, x++) {
            h.setBlock(new BlockPos(x, 1, 1), ModBlocks.SILVER_CONDUIT.get().defaultBlockState()
                    .setValue(SilverConduitBlock.AXIS, Direction.Axis.X));
        }
        for (int i = 0; i < alembics; i++, x++) {
            h.setBlock(new BlockPos(x, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        }
    }

    private static ArcanaNetwork networkAt(GameTestHelper h, BlockPos rel) {
        return ArcanaNetworkManager.get(h.getLevel()).networkAt(h.absolutePos(rel));
    }

    private static ArcanaBlockEntity part(GameTestHelper h, BlockPos rel) {
        return h.getBlockEntity(rel) instanceof ArcanaBlockEntity be ? be : null;
    }

    @GameTest(template = PLATE)
    public static void networkFormsAndCarriesLoad(GameTestHelper h) {
        build(h, 2, 1);
        h.succeedWhen(() -> {
            ArcanaNetwork net = networkAt(h, ARRAY);
            h.assertTrue(net != null && net.size() == 4, "expected one network of 4 parts");
            h.assertTrue(networkAt(h, new BlockPos(3, 1, 1)) == net, "alembic should share the array's network");
            var s = part(h, new BlockPos(3, 1, 1)).getSnapshot();
            h.assertTrue(s.state() == NetworkState.WORKING, "expected Working, got " + s.state());
            h.assertTrue(s.capacity() == 64 && s.load() == 16, "expected 16 / 64 Ar, got " + s.load() + " / " + s.capacity());
        });
    }

    @GameTest(template = PLATE)
    public static void breakingAConduitSplitsTheNetwork(GameTestHelper h) {
        build(h, 2, 1);
        h.runAfterDelay(5, () -> h.setBlock(new BlockPos(1, 1, 1), Blocks.AIR.defaultBlockState()));
        h.runAfterDelay(10, () -> h.succeedWhen(() -> {
            h.assertTrue(networkAt(h, ARRAY) != networkAt(h, new BlockPos(3, 1, 1)), "network should have split");
            var s = part(h, new BlockPos(3, 1, 1)).getSnapshot();
            h.assertTrue(s.state() == NetworkState.DORMANT, "cut-off alembic should be Dormant, got " + s.state());
        }));
    }

    @GameTest(template = PLATE, timeoutTicks = 200)
    public static void fourAlembicsRunFiveOverdraw(GameTestHelper h) {
        build(h, 1, 4);
        h.runAfterDelay(60, () -> {
            var s = part(h, new BlockPos(2, 1, 1)).getSnapshot();
            h.assertTrue(s.stage() == 0 && s.load() == 64, "4 alembics on one array should not overdraw (load " + s.load() + ")");
            h.setBlock(new BlockPos(6, 1, 1), ModBlocks.ALEMBIC.get().defaultBlockState());
        });
        // Stage 1 starts only after the 2 s debounce.
        h.runAfterDelay(70, () -> h.assertTrue(part(h, new BlockPos(2, 1, 1)).getSnapshot().stage() == 0, "stage 1 should wait for the debounce"));
        h.runAfterDelay(110, () -> h.succeedWhen(() -> {
            var s = part(h, new BlockPos(2, 1, 1)).getSnapshot();
            h.assertTrue(s.stage() == 1, "expected stage 1 overdraw, got stage " + s.stage());
            h.assertTrue(Math.abs(s.speed() - 64f / 80f) < 0.01f, "devices should run at capacity / load, got " + s.speed());
        }));
    }

    @GameTest(template = PLATE, timeoutTicks = 400)
    public static void alembicBrewsAnElixir(GameTestHelper h) {
        build(h, 1, 1);
        BlockPos alembicPos = new BlockPos(2, 1, 1);
        h.runAfterDelay(2, () -> {
            AlembicBlockEntity a = (AlembicBlockEntity) h.getBlockEntity(alembicPos);
            a.insertReagent(new ItemStack(Items.GLASS_BOTTLE));
            a.insertReagent(new ItemStack(Items.GLOW_BERRIES));
            a.insertReagent(new ItemStack(Items.AMETHYST_SHARD));
        });
        h.succeedWhen(() -> {
            AlembicBlockEntity a = (AlembicBlockEntity) h.getBlockEntity(alembicPos);
            ItemStack out = a.getAutomationHandler().getStackInSlot(AlembicBlockEntity.OUTPUT_SLOT);
            h.assertTrue(out.is(ModItems.ELIXIR_OF_CLEAR_SIGHT.get()), "expected an elixir of clear sight");
        });
    }

    @GameTest(template = PLATE)
    public static void arrayUnderARoofGivesNothing(GameTestHelper h) {
        build(h, 1, 1);
        h.setBlock(ARRAY.above(), Blocks.STONE.defaultBlockState());
        h.runAfterDelay(30, () -> h.succeedWhen(() -> {
            var s = part(h, new BlockPos(2, 1, 1)).getSnapshot();
            h.assertTrue(s.state() == NetworkState.DORMANT && s.capacity() == 0, "a roofed array should give 0 Ar");
        }));
    }
}
