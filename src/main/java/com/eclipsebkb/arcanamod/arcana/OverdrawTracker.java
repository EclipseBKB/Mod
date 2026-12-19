package com.eclipsebkb.arcanamod.arcana;

/**
 * Debounces overdraw stages (draft spec): a stage starts only after the ratio stays above its line for
 * {@link #DEBOUNCE_TICKS}, and ends once the ratio stays {@link #HYSTERESIS} below that line for the same time.
 * This stops flicker at dawn or when an offering runs out.
 */
public final class OverdrawTracker {
    public static final int DEBOUNCE_TICKS = 40; // 2 seconds
    public static final double HYSTERESIS = 0.05;

    private int stage;
    private int upTicks;
    private int downTicks;

    public int stage() {
        return stage;
    }

    /** Clears the stage at once, for example when a network is rebuilt or suspended. */
    public void reset() {
        stage = 0;
        upTicks = 0;
        downTicks = 0;
    }

    /**
     * Advances by {@code ticks} game ticks at the given ratio and returns the debounced stage.
     */
    public int update(double ratio, int ticks) {
        int raw = ArcanaMath.rawStage(ratio);
        if (raw > stage) {
            downTicks = 0;
            upTicks += ticks;
            if (upTicks >= DEBOUNCE_TICKS) {
                stage = raw;
                upTicks = 0;
            }
        } else if (raw < stage) {
            upTicks = 0;
            // Leave a stage only when clearly under its line.
            double line = ArcanaMath.STAGE_THRESHOLDS[stage - 1];
            if (ratio <= line - HYSTERESIS) {
                downTicks += ticks;
                if (downTicks >= DEBOUNCE_TICKS) {
                    stage = Math.max(raw, ArcanaMath.rawStage(ratio + HYSTERESIS));
                    downTicks = 0;
                }
            } else {
                downTicks = 0;
            }
        } else {
            upTicks = 0;
            downTicks = 0;
        }
        return stage;
    }
}
