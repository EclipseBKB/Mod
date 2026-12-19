package com.eclipsebkb.arcanamod.block.entity;

import com.eclipsebkb.arcanamod.arcana.NetworkState;
import com.eclipsebkb.arcanamod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Sigil wheel. Spin speed follows load (design doc: "speed shows load"). In overdraw it stutters: it catches
 * for a few ticks at random, then lurches on. From overdraw stage 2 its sigils flicker.
 */
public class SigilWheelBlockEntity extends ArcanaBlockEntity {
    /** Top speed in degrees per tick (about 33 rpm), reached at full load. */
    public static final float MAX_DEGREES_PER_TICK = 12f;

    private float angle;
    private float prevAngle;
    private float velocity;
    private int stutterTicks;
    private float flicker = 1f;

    public SigilWheelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SIGIL_WHEEL.get(), pos, state);
    }

    public void clientTick() {
        if (level == null) return;
        prevAngle = angle;
        float target = snapshot.wheelSpin() * MAX_DEGREES_PER_TICK;
        if (snapshot.state() == NetworkState.OVERDRAWN) {
            if (stutterTicks > 0) {
                stutterTicks--;
                target = 0;
            } else if (level.random.nextFloat() < 0.06f) {
                stutterTicks = 2 + level.random.nextInt(5);
            }
        } else {
            stutterTicks = 0;
        }
        // Overdraw stage 2: the sigils flicker, dimming in fits.
        if (snapshot.stage() >= 2 && level.random.nextFloat() < 0.12f) {
            flicker = 0.2f + level.random.nextFloat() * 0.4f;
        } else {
            flicker = Mth.lerp(0.3f, flicker, 1f);
        }
        // Eased, never snapping: the wheel spins up and winds down.
        velocity = Mth.lerp(stutterTicks > 0 ? 0.6f : 0.08f, velocity, target);
        angle += velocity;
        if (angle >= 360f) {
            angle -= 360f;
            prevAngle -= 360f;
        }
    }

    /** Brightness multiplier for the wheel's sigils: 1 normally, flickering in overdraw stage 2 and up. */
    public float getFlicker() {
        return flicker;
    }

    /** Interpolated angle in degrees for rendering. */
    public float getAngle(float partialTick) {
        return Mth.lerp(partialTick, prevAngle, angle);
    }
}
