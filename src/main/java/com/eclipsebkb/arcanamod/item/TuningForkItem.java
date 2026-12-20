package com.eclipsebkb.arcanamod.item;

import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.block.entity.VibrationSourceBlockEntity;
import com.eclipsebkb.arcanamod.block.entity.ChimeBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Predicate;

/**
 * Tuning fork. Use on a chime to step it to the next pitch the player knows (sneak to step down). Use on a source
 * to make it hum its favoured note clearly, so a chime can be matched to it by ear.
 *
 * <p>Only the three middle pitches are known at first. Discovering the low and high pitches (deep ruins, the Veil)
 * is not built yet, so for now players in creative mode know all five.
 */
public class TuningForkItem extends Item implements ArcanaTool {
    public TuningForkItem(Properties properties) {
        super(properties);
    }

    public static Predicate<Pitch> knownPitches(Player player) {
        return player != null && player.getAbilities().instabuild ? p -> true : Pitch::knownAtFirst;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockEntity be = level.getBlockEntity(ctx.getClickedPos());
        Player player = ctx.getPlayer();
        if (be instanceof ChimeBlockEntity chime) {
            if (!level.isClientSide) {
                boolean down = player != null && player.isShiftKeyDown();
                Pitch next = chime.getPitch().next(knownPitches(player), down);
                chime.retune(next);
                if (player != null) {
                    player.displayClientMessage(Component.translatable("arcanamod.tuned",
                            Component.translatable("arcanamod.pitch." + next.getSerializedName())), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (be instanceof VibrationSourceBlockEntity source) {
            if (!level.isClientSide) source.soundNote();
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
