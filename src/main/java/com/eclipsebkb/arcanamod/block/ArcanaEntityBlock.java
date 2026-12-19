package com.eclipsebkb.arcanamod.block;

import com.eclipsebkb.arcanamod.arcana.ArcanaConnectable;
import com.eclipsebkb.arcanamod.block.entity.ArcanaBlockEntity;
import com.eclipsebkb.arcanamod.arcana.ArcanaSnapshot;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Shared behaviour for Arcana blocks: an empty-handed use shows the network readout above the hotbar. */
public abstract class ArcanaEntityBlock extends Block implements EntityBlock, ArcanaConnectable {
    protected ArcanaEntityBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof ArcanaBlockEntity be) {
            if (!level.isClientSide) player.displayClientMessage(readout(be.getSnapshot()), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    /**
     * A stand-in for the seer's monocle (not in this slice): "Working · 32 / 64 Ar".
     */
    public static Component readout(ArcanaSnapshot s) {
        ChatFormatting colour = switch (s.state()) {
            case DORMANT -> ChatFormatting.DARK_GRAY;
            case IDLE -> ChatFormatting.GRAY;
            case WORKING -> ChatFormatting.AQUA;
            case NEAR_CAPACITY -> ChatFormatting.GOLD;
            case OVERDRAWN -> ChatFormatting.RED;
        };
        Component state = s.stage() > 0
                ? Component.translatable("arcanamod.state.overdrawn_stage", s.stage())
                : Component.translatable("arcanamod.state." + s.state().name().toLowerCase(java.util.Locale.ROOT));
        return Component.translatable("arcanamod.readout", state,
                String.format(java.util.Locale.ROOT, "%.0f", s.load()),
                String.format(java.util.Locale.ROOT, "%.0f", s.capacity())).withStyle(colour);
    }
}
