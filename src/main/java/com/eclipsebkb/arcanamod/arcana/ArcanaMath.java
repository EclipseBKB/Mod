package com.eclipsebkb.arcanamod.arcana;

/**
 * Pure maths for the Arcana current, kept free of Minecraft classes so it can be unit tested.
 *
 * <p>Model (draft Arcana spec, unconfirmed): sources add <b>capacity</b> in Ar, devices add <b>load</b> in Ar,
 * and the current carries an <b>intensity</b> multiplier. A device's load is its base draw times the intensity
 * it receives, and it works that much faster. Chimes step intensity up and down like gear ratios (see
 * {@link IntensitySolver}).
 */
public final class ArcanaMath {
    /** Ratio at which a network counts as near capacity. */
    public static final double NEAR_CAPACITY_RATIO = 0.75;
    /** Overdraw stage thresholds on load / capacity: stage 1 above 1.0, stage 2 above 1.25, stage 3 above 1.5. */
    public static final double[] STAGE_THRESHOLDS = {1.0, 1.25, 1.5};

    public static final double MIN_INTENSITY = 0.25;
    public static final double MAX_INTENSITY = 4.0;

    private ArcanaMath() {
    }

    public static double deviceLoad(double baseDraw, double intensity) {
        return baseDraw * clampIntensity(intensity);
    }

    public static double clampIntensity(double intensity) {
        return Math.max(MIN_INTENSITY, Math.min(MAX_INTENSITY, intensity));
    }

    /** Load divided by capacity. Any load on zero capacity counts as infinitely overdrawn. */
    public static double ratio(double load, double capacity) {
        if (load <= 0) return 0;
        if (capacity <= 0) return Double.POSITIVE_INFINITY;
        return load / capacity;
    }

    /** The overdraw stage a ratio sits in right now, ignoring debounce: 0 (none) to 3. */
    public static int rawStage(double ratio) {
        int stage = 0;
        for (int i = 0; i < STAGE_THRESHOLDS.length; i++) {
            if (ratio > STAGE_THRESHOLDS[i]) stage = i + 1;
        }
        return stage;
    }

    /**
     * How fast devices work, as a fraction of full speed, for a given (debounced) stage.
     * Stage 1: full speed / ratio. Stage 2: full speed / ratio squared. Stage 3: stopped.
     */
    public static double speedMultiplier(int stage, double ratio) {
        return switch (stage) {
            case 0 -> 1.0;
            case 1 -> 1.0 / Math.max(1.0, ratio);
            case 2 -> 1.0 / Math.max(1.0, ratio * ratio);
            default -> 0.0;
        };
    }

    public static NetworkState state(boolean complete, double capacity, double load, int stage) {
        if (!complete || capacity <= 0) return NetworkState.DORMANT;
        if (stage > 0) return NetworkState.OVERDRAWN;
        if (load <= 0) return NetworkState.IDLE;
        double ratio = ratio(load, capacity);
        return ratio > NEAR_CAPACITY_RATIO ? NetworkState.NEAR_CAPACITY : NetworkState.WORKING;
    }

    /**
     * Sigil wheel spin, as a fraction of its top speed. The design doc says "speed shows load", so spin follows
     * the share of capacity in use, with a slow idle turn when the network runs but nothing draws, and slows with
     * devices when overdrawn.
     */
    public static double wheelSpin(NetworkState state, double capacity, double load, double speedMultiplier) {
        if (!state.isRunning()) return 0;
        double used = Math.min(1.0, ratio(load, capacity));
        return (0.15 + 0.85 * used) * speedMultiplier;
    }

    // --- chimes ---------------------------------------------------------------------------------------------

    /** Share of a source's vibration a chime turns into Arcana: favoured note, same note another octave, other. */
    public static final double FAVOURED_EFFICIENCY = 1.0;
    public static final double OCTAVE_EFFICIENCY = 0.75;
    public static final double OFF_NOTE_EFFICIENCY = 0.5;

    /**
     * How well a chime at {@code chime} turns a source's vibration into Arcana, when the source favours
     * {@code favoured}. Any chime works beside any source; the favoured note works best.
     */
    public static double chimeEfficiency(Pitch favoured, Pitch chime) {
        if (chime == favoured) return FAVOURED_EFFICIENCY;
        if (chime.sameNoteAs(favoured)) return OCTAVE_EFFICIENCY;
        return OFF_NOTE_EFFICIENCY;
    }

    /**
     * Strain detunes the chimes rather than adding a note: under heavy load they sag slightly flat, overdrawn they
     * sag further and sound properly wrong. Returns a multiplier on the chime's pitch.
     */
    public static float detune(NetworkState state, int stage) {
        return switch (state) {
            case NEAR_CAPACITY -> 0.97f;             // about half a semitone flat: the chord wobbles
            case OVERDRAWN -> switch (stage) {
                case 1 -> 0.94f;                     // a semitone flat: wrong
                case 2 -> 0.91f;
                default -> 0.88f;
            };
            default -> 1.0f;
        };
    }

    /**
     * Chime swing amplitude in degrees: gentle taps under light load, wider and harder under heavy load,
     * still when the network is not running.
     */
    public static float chimeSwingAmplitude(NetworkState state, double ratio) {
        if (!state.isRunning()) return 0;
        if (state == NetworkState.IDLE) return 2f;
        return (float) (3.0 + 13.0 * Math.min(1.25, ratio));
    }

    /** Chime swing period in ticks: high chimes swing fast in short arcs, low chimes slowly in long ones. */
    public static float chimeSwingPeriod(Pitch pitch) {
        return 24f / pitch.frequency();
    }

    /**
     * Celestial array output in Ar (draft spec): 64 by day; by night 32 at new moon up to 96 at full moon.
     * Output dips through dawn and dusk, and drops in rain (x0.75) and thunder (x0.5).
     *
     * @param dayTime        time of day in ticks, 0..23999 (0 = sunrise)
     * @param moonBrightness 1.0 at full moon, 0.0 at new moon
     */
    public static double celestialOutput(long dayTime, float moonBrightness, boolean raining, boolean thundering) {
        double day = 64;
        double night = 32 + 64 * moonBrightness;
        long t = Math.floorMod(dayTime, 24000L);
        double out;
        // Dusk: 11500..12500 blends day into night. Dawn: 23500..24000 + 0..500 blends night into day.
        if (t >= 11500 && t < 12500) {
            out = blendWithDip(day, night, (t - 11500) / 1000.0);
        } else if (t >= 23500) {
            out = blendWithDip(night, day, (t - 23500) / 1000.0);
        } else if (t < 500) {
            out = blendWithDip(night, day, (t + 500) / 1000.0);
        } else if (t < 11500) {
            out = day;
        } else {
            out = night;
        }
        if (thundering) out *= 0.5;
        else if (raining) out *= 0.75;
        return out;
    }

    /** Linear blend from a to b that sags to half at the midpoint, so the changeover reads as a dip. */
    static double blendWithDip(double a, double b, double t) {
        double base = a + (b - a) * t;
        return base * (1.0 - 0.5 * Math.sin(Math.PI * t));
    }

    // --- geode resonator and earth current -------------------------------------------------------------------

    /** Y at and above which a geode resonator gives nothing: roughly sea level, so it must be built below ground. */
    public static final int GEODE_SURFACE_Y = 64;
    /** Output just below the surface, rising by {@link #GEODE_AR_PER_BLOCK} per block of depth up to the max. */
    public static final double GEODE_MIN_OUTPUT = 16;
    public static final double GEODE_MAX_OUTPUT = 64;
    public static final double GEODE_AR_PER_BLOCK = 0.4;

    /**
     * Geode resonator output in Ar before its chime (guessed numbers): nothing with open sky above or at
     * Y {@value #GEODE_SURFACE_Y} and up; 16 Ar just below that, rising 0.4 Ar per block deeper to 64 Ar from Y -57 down.
     * Steady: no day, night or weather swings.
     */
    public static double geodeOutput(int y, boolean seesSky) {
        if (seesSky || y >= GEODE_SURFACE_Y) return 0;
        int depth = GEODE_SURFACE_Y - y;
        return Math.min(GEODE_MAX_OUTPUT, GEODE_MIN_OUTPUT + (depth - 1) * GEODE_AR_PER_BLOCK);
    }

    /**
     * Whether earth-current devices (the homunculus, later) can run: the network needs earth current from a geode
     * resonator, and their combined load must fit inside it. Other sources' Arcana never counts.
     */
    public static boolean earthCurrentSuffices(double earthCapacity, double earthLoad) {
        return earthCapacity > 0 && earthLoad <= earthCapacity;
    }

    // --- silver by moonlight ---------------------------------------------------------------------------------

    /** Moonlit ticks for one iron ingot to turn to silver at full moon (guessed: 1 minute, so 8 in one night). */
    public static final int SILVER_TICKS_PER_INGOT = 1200;

    /** True while the moon is up: dusk to dawn, 13000..22999 in day ticks. */
    public static boolean moonUp(long dayTime) {
        long t = Math.floorMod(dayTime, 24000L);
        return t >= 13000 && t < 23000;
    }

    /**
     * How fast iron in a crucible "drinks the moon", as a multiple of full-moon speed: 0 by day or in rain, else
     * from 0.25 at new moon up to 1 at full moon (guessed).
     */
    public static double moonlightRate(long dayTime, float moonBrightness, boolean rainedOn) {
        if (rainedOn || !moonUp(dayTime)) return 0;
        return 0.25 + 0.75 * Math.max(0f, Math.min(1f, moonBrightness));
    }
}
