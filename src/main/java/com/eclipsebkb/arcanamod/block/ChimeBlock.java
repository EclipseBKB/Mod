package com.eclipsebkb.arcanamod.block;

import com.eclipsebkb.arcanamod.arcana.Pitch;
import com.eclipsebkb.arcanamod.block.entity.ChimeBlockEntity;
import com.eclipsebkb.arcanamod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * A chime: one large block, an engraved housing with a single hanging chime. Chimes are what turn a source's
 * vibration into Arcana, and they drive the chimes beside them like meshed cogwheels, stepping intensity by the
 * ratio of their pitches. Connects on every side.
 *
 * <p>A tuning fork changes the pitch. A felt damper silences it without breaking the network; sneak-use with an
 * empty hand takes the damper back off.
 */
public class ChimeBlock extends ArcanaEntityBlock {
    public static final EnumProperty<Pitch> PITCH = EnumProperty.create("pitch", Pitch.class);
    public static final BooleanProperty DAMPED = BooleanProperty.create("damped");

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 2, 16),
            Block.box(0, 14, 0, 16, 16, 16),
            Block.box(0, 2, 0, 2, 14, 2), Block.box(14, 2, 0, 16, 14, 2),
            Block.box(0, 2, 14, 2, 14, 16), Block.box(14, 2, 14, 16, 14, 16),
            Block.box(5, 2, 5, 11, 14, 11));

    public ChimeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PITCH, Pitch.MIDDLE_C).setValue(DAMPED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PITCH, DAMPED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean connectsTo(BlockState state, Direction side) {
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isShiftKeyDown() && state.getValue(DAMPED)) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(DAMPED, false), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 0.8f, 1.0f);
                if (!player.getAbilities().instabuild) {
                    ItemStack felt = new ItemStack(ModItems.FELT_DAMPER.get());
                    if (!player.addItem(felt)) player.drop(felt, false);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.triggerEvent(id, param);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChimeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, p, s, be) -> {
            if (be instanceof ChimeBlockEntity c) c.clientTick();
        } : null;
    }
}
