package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.block.*;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ArcanaMod.MOD_ID);

    public static final DeferredBlock<CelestialArrayBlock> CELESTIAL_ARRAY = BLOCKS.register("celestial_array",
            () -> new CelestialArrayBlock(metal(MapColor.GOLD).noOcclusion()
                    .lightLevel(s -> s.getValue(ArcanaPoweredBlock.POWER).light())));

    public static final DeferredBlock<SilverConduitBlock> SILVER_CONDUIT = BLOCKS.register("silver_conduit",
            () -> new SilverConduitBlock(metal(MapColor.METAL).strength(1.5f).noOcclusion()
                    .lightLevel(s -> s.getValue(ArcanaPoweredBlock.POWER) == ArcanaPower.LIT ? 2 : 0)));

    public static final DeferredBlock<SigilWheelBlock> SIGIL_WHEEL = BLOCKS.register("sigil_wheel",
            () -> new SigilWheelBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f)
                    .sound(SoundType.WOOD).noOcclusion()));

    public static final DeferredBlock<AlembicBlock> ALEMBIC = BLOCKS.register("alembic",
            () -> new AlembicBlock(metal(MapColor.COLOR_ORANGE).noOcclusion()
                    .lightLevel(s -> s.getValue(ArcanaPoweredBlock.POWER).light())));

    public static final DeferredBlock<ChimeBlock> CHIME = BLOCKS.register("chime",
            () -> new ChimeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.0f)
                    .sound(SoundType.WOOD).noOcclusion()));

    public static final DeferredBlock<GeodeResonatorBlock> GEODE_RESONATOR = BLOCKS.register("geode_resonator",
            () -> new GeodeResonatorBlock(metal(MapColor.COLOR_PURPLE).noOcclusion().sound(SoundType.AMETHYST)
                    .lightLevel(s -> s.getValue(ArcanaPoweredBlock.POWER).light())));

    public static final DeferredBlock<CrucibleBlock> CRUCIBLE = BLOCKS.register("crucible",
            () -> new CrucibleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(1.25f, 4.2f)
                    .sound(SoundType.DECORATED_POT).requiresCorrectToolForDrops().noOcclusion()));

    private static BlockBehaviour.Properties metal(MapColor colour) {
        return BlockBehaviour.Properties.of().mapColor(colour).strength(2.5f, 6f).sound(SoundType.METAL)
                .requiresCorrectToolForDrops();
    }

    private ModBlocks() {
    }
}
