package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import com.eclipsebkb.arcanamod.block.entity.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ArcanaMod.MOD_ID);

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CelestialArrayBlockEntity>> CELESTIAL_ARRAY =
            BLOCK_ENTITIES.register("celestial_array", () -> BlockEntityType.Builder.of(CelestialArrayBlockEntity::new, ModBlocks.CELESTIAL_ARRAY.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SilverConduitBlockEntity>> SILVER_CONDUIT =
            BLOCK_ENTITIES.register("silver_conduit", () -> BlockEntityType.Builder.of(SilverConduitBlockEntity::new, ModBlocks.SILVER_CONDUIT.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SigilWheelBlockEntity>> SIGIL_WHEEL =
            BLOCK_ENTITIES.register("sigil_wheel", () -> BlockEntityType.Builder.of(SigilWheelBlockEntity::new, ModBlocks.SIGIL_WHEEL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlembicBlockEntity>> ALEMBIC =
            BLOCK_ENTITIES.register("alembic", () -> BlockEntityType.Builder.of(AlembicBlockEntity::new, ModBlocks.ALEMBIC.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChimeBlockEntity>> CHIME =
            BLOCK_ENTITIES.register("chime", () -> BlockEntityType.Builder.of(ChimeBlockEntity::new, ModBlocks.CHIME.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeodeResonatorBlockEntity>> GEODE_RESONATOR =
            BLOCK_ENTITIES.register("geode_resonator", () -> BlockEntityType.Builder.of(GeodeResonatorBlockEntity::new, ModBlocks.GEODE_RESONATOR.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> CRUCIBLE =
            BLOCK_ENTITIES.register("crucible", () -> BlockEntityType.Builder.of(CrucibleBlockEntity::new, ModBlocks.CRUCIBLE.get()).build(null));

    private ModBlockEntities() {
    }
}
