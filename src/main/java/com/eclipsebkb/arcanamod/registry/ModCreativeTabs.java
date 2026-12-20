package com.eclipsebkb.arcanamod.registry;

import com.eclipsebkb.arcanamod.ArcanaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ArcanaMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.arcanamod"))
            .icon(() -> ModItems.CELESTIAL_ARRAY.get().getDefaultInstance())
            .displayItems((params, out) -> {
                out.accept(ModItems.CRUCIBLE.get());
                out.accept(ModItems.CELESTIAL_ARRAY.get());
                out.accept(ModItems.GEODE_RESONATOR.get());
                out.accept(ModItems.CHIME.get());
                out.accept(ModItems.TUNING_FORK.get());
                out.accept(ModItems.FELT_DAMPER.get());
                out.accept(ModItems.SILVER_CONDUIT.get());
                out.accept(ModItems.SIGIL_WHEEL.get());
                out.accept(ModItems.ALEMBIC.get());
                out.accept(ModItems.SILVER_INGOT.get());
                out.accept(ModItems.ELIXIR_OF_CLEAR_SIGHT.get());
                out.accept(ModItems.ELIXIR_OF_FEATHERFALL.get());
            })
            .build());

    private ModCreativeTabs() {
    }
}
