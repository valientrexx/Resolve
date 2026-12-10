package com.resolve.resolve.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ResolveConfig {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.DoubleValue STARTING_MAX_RESOLVE;
    private static final ForgeConfigSpec.DoubleValue HARD_MAX_RESOLVE;
    private static final ForgeConfigSpec.DoubleValue PASSIVE_REGEN_PERCENT_PER_SECOND;
    private static final ForgeConfigSpec.DoubleValue COMBAT_REGEN_PERCENT_PER_SECOND;
    private static final ForgeConfigSpec.DoubleValue LOW_HEALTH_BONUS_PERCENT_PER_SECOND;
    private static final ForgeConfigSpec.DoubleValue LOW_HEALTH_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue COMBAT_TIMEOUT_SECONDS;
    private static final ForgeConfigSpec.DoubleValue GROWTH_COST_MAX_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue OUT_OF_COMBAT_GROWTH_PERCENT;

    private static final ForgeConfigSpec.DoubleValue VIGOR_ACTIVATION_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue VIGOR_SHUTOFF_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue VIGOR_FLICKER_GUARD_POINTS;
    private static final ForgeConfigSpec.DoubleValue VIGOR_DRAIN_PERCENT_PER_SECOND;
    private static final ForgeConfigSpec.DoubleValue VIGOR_DAMAGE_REDUCTION_PERCENT;
    private static final ForgeConfigSpec.DoubleValue VIGOR_MOVEMENT_SPEED_PERCENT;

    private static final ForgeConfigSpec.DoubleValue MAX_DAMAGE_REDUCTION_CAP_PERCENT;
    private static final ForgeConfigSpec.DoubleValue MAX_MOVEMENT_SPEED_CAP_PERCENT;
    private static final ForgeConfigSpec.DoubleValue MAX_OFFENSE_BONUS_CAP_PERCENT;

    private static final ForgeConfigSpec.IntValue IMPACT_MAX_RINGS;
    private static final ForgeConfigSpec.IntValue IMPACT_HITS_PER_RING;
    private static final ForgeConfigSpec.DoubleValue IMPACT_COST_PERCENT_PER_RING;
    private static final ForgeConfigSpec.DoubleValue IMPACT_FLICKER_GUARD_POINTS;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_1_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_2_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_3_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_4_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_5_THRESHOLD_PERCENT;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_1_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_2_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_3_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_4_MULTIPLIER;
    private static final ForgeConfigSpec.DoubleValue IMPACT_RING_5_MULTIPLIER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("resolve");

        STARTING_MAX_RESOLVE = builder
                .comment("Starting maximum Resolve for a new player.")
                .defineInRange("startingMaxResolve", 100.0, 1.0, 10000.0);

        HARD_MAX_RESOLVE = builder
                .comment("Hard cap for maximum Resolve.")
                .defineInRange("hardMaxResolve", 1000.0, 1.0, 100000.0);

        PASSIVE_REGEN_PERCENT_PER_SECOND = builder
                .comment("Passive Resolve regeneration as a percentage of current max Resolve per second.")
                .defineInRange("passiveRegenPercentPerSecond", 1.0, 0.0, 100.0);

        COMBAT_REGEN_PERCENT_PER_SECOND = builder
                .comment("Combat Resolve regeneration as a percentage of current max Resolve per second (replaces passive regen).")
                .defineInRange("combatRegenPercentPerSecond", 3.0, 0.0, 100.0);

        LOW_HEALTH_BONUS_PERCENT_PER_SECOND = builder
                .comment("Bonus Resolve regeneration as a percentage of current max Resolve per second when at or below lowHealthThresholdPercent.")
                .defineInRange("lowHealthBonusPercentPerSecond", 0.5, 0.0, 100.0);

        LOW_HEALTH_THRESHOLD_PERCENT = builder
                .comment("Health percentage at or below which the low-health Resolve regeneration bonus applies.")
                .defineInRange("lowHealthThresholdPercent", 30.0, 0.0, 100.0);

        COMBAT_TIMEOUT_SECONDS = builder
                .comment("Seconds after the last hostile hit before leaving combat.")
                .defineInRange("combatTimeoutSeconds", 10.0, 0.5, 600.0);

        GROWTH_COST_MAX_MULTIPLIER = builder
                .comment("Resolve spent per +1 max Resolve as a multiple of current max Resolve (e.g. 0.5 = 50 spent at 100 max).")
                .defineInRange("growthCostMaxMultiplier", 0.5, 0.01, 100.0);

        OUT_OF_COMBAT_GROWTH_PERCENT = builder
                .comment("Percentage of normal max-Resolve growth earned when spending Resolve outside combat.")
                .defineInRange("outOfCombatGrowthPercent", 10.0, 0.0, 100.0);

        builder.pop();

        builder.push("vigor");

        VIGOR_ACTIVATION_THRESHOLD_PERCENT = builder
                .comment("Minimum Resolve percentage required to turn Vigor on.")
                .defineInRange("activationThresholdPercent", 35.0, 0.0, 100.0);

        VIGOR_SHUTOFF_THRESHOLD_PERCENT = builder
                .comment("Resolve percentage below which Vigor automatically shuts off.")
                .defineInRange("shutoffThresholdPercent", 35.0, 0.0, 100.0);

        VIGOR_FLICKER_GUARD_POINTS = builder
                .comment("Extra percentage points above shutoffThresholdPercent required to re-enable Vigor after it auto-shuts off.")
                .defineInRange("flickerGuardPoints", 5.0, 0.0, 100.0);

        VIGOR_DRAIN_PERCENT_PER_SECOND = builder
                .comment("Vigor Resolve drain as a percentage of current max Resolve per second.")
                .defineInRange("drainPercentPerSecond", 1.0, 0.0, 100.0);

        VIGOR_DAMAGE_REDUCTION_PERCENT = builder
                .comment("Damage reduction percentage granted while Vigor is active.")
                .defineInRange("damageReductionPercent", 15.0, 0.0, 100.0);

        VIGOR_MOVEMENT_SPEED_PERCENT = builder
                .comment("Movement speed bonus percentage granted while Vigor is active.")
                .defineInRange("movementSpeedPercent", 10.0, 0.0, 500.0);

        builder.pop();

        builder.push("caps");

        MAX_DAMAGE_REDUCTION_CAP_PERCENT = builder
                .comment("Maximum total mod-granted defensive damage reduction percentage.")
                .defineInRange("maxDamageReductionPercent", 50.0, 0.0, 100.0);

        MAX_MOVEMENT_SPEED_CAP_PERCENT = builder
                .comment("Maximum total mod-granted movement speed bonus percentage.")
                .defineInRange("maxMovementSpeedPercent", 50.0, 0.0, 500.0);

        MAX_OFFENSE_BONUS_CAP_PERCENT = builder
                .comment("Maximum total mod-granted additive offensive bonus percentage.")
                .defineInRange("maxOffenseBonusPercent", 100.0, 0.0, 1000.0);

        builder.pop();

        builder.push("impact");

        IMPACT_MAX_RINGS = builder
                .comment("Maximum number of Impact rings a player can earn.")
                .defineInRange("maxRings", 5, 1, 5);

        IMPACT_HITS_PER_RING = builder
                .comment("Hostile combat hits required to build one Impact ring.")
                .defineInRange("hitsPerRing", 10, 1, 1000);

        IMPACT_COST_PERCENT_PER_RING = builder
                .comment("Resolve spent per enhanced attack as a percentage of current max Resolve per active ring.")
                .defineInRange("costPercentPerRing", 0.5, 0.0, 100.0);

        IMPACT_FLICKER_GUARD_POINTS = builder
                .comment("Extra percentage points above a ring threshold required to restore that ring after it drops below threshold.")
                .defineInRange("flickerGuardPoints", 5.0, 0.0, 100.0);

        IMPACT_RING_1_THRESHOLD_PERCENT = builder
                .comment("Minimum Resolve percentage for Impact ring 1.")
                .defineInRange("ring1ThresholdPercent", 50.0, 0.0, 100.0);

        IMPACT_RING_2_THRESHOLD_PERCENT = builder
                .comment("Minimum Resolve percentage for Impact ring 2.")
                .defineInRange("ring2ThresholdPercent", 62.5, 0.0, 100.0);

        IMPACT_RING_3_THRESHOLD_PERCENT = builder
                .comment("Minimum Resolve percentage for Impact ring 3.")
                .defineInRange("ring3ThresholdPercent", 75.0, 0.0, 100.0);

        IMPACT_RING_4_THRESHOLD_PERCENT = builder
                .comment("Minimum Resolve percentage for Impact ring 4.")
                .defineInRange("ring4ThresholdPercent", 85.0, 0.0, 100.0);

        IMPACT_RING_5_THRESHOLD_PERCENT = builder
                .comment("Minimum Resolve percentage for Impact ring 5.")
                .defineInRange("ring5ThresholdPercent", 95.0, 0.0, 100.0);

        IMPACT_RING_1_MULTIPLIER = builder
                .comment("Damage multiplier for 1 active Impact ring.")
                .defineInRange("ring1Multiplier", 1.3, 1.0, 100.0);

        IMPACT_RING_2_MULTIPLIER = builder
                .comment("Damage multiplier for 2 active Impact rings.")
                .defineInRange("ring2Multiplier", 1.7, 1.0, 100.0);

        IMPACT_RING_3_MULTIPLIER = builder
                .comment("Damage multiplier for 3 active Impact rings.")
                .defineInRange("ring3Multiplier", 2.2, 1.0, 100.0);

        IMPACT_RING_4_MULTIPLIER = builder
                .comment("Damage multiplier for 4 active Impact rings.")
                .defineInRange("ring4Multiplier", 3.0, 1.0, 100.0);

        IMPACT_RING_5_MULTIPLIER = builder
                .comment("Damage multiplier for 5 active Impact rings.")
                .defineInRange("ring5Multiplier", 4.0, 1.0, 100.0);

        builder.pop();

        SPEC = builder.build();
    }

    private ResolveConfig() {
    }

    private static double getDouble(ForgeConfigSpec.DoubleValue value, double fallback) {
        return SPEC.isLoaded() ? value.get() : fallback;
    }

    private static int getInt(ForgeConfigSpec.IntValue value, int fallback) {
        return SPEC.isLoaded() ? value.get() : fallback;
    }

    public static double getStartingMaxResolve() {
        return getDouble(STARTING_MAX_RESOLVE, 100.0);
    }

    public static double getHardMaxResolve() {
        return Math.max(getStartingMaxResolve(), getDouble(HARD_MAX_RESOLVE, 1000.0));
    }

    public static double getPassiveRegenPercentPerSecond() {
        return getDouble(PASSIVE_REGEN_PERCENT_PER_SECOND, 1.0);
    }

    public static double getCombatRegenPercentPerSecond() {
        return getDouble(COMBAT_REGEN_PERCENT_PER_SECOND, 3.0);
    }

    public static double getLowHealthBonusPercentPerSecond() {
        return getDouble(LOW_HEALTH_BONUS_PERCENT_PER_SECOND, 0.5);
    }

    public static float getLowHealthThreshold() {
        return (float) (getDouble(LOW_HEALTH_THRESHOLD_PERCENT, 30.0) / 100.0);
    }

    public static int getCombatTimeoutTicks() {
        return Math.max(1, (int) Math.round(getDouble(COMBAT_TIMEOUT_SECONDS, 10.0) * 20.0));
    }

    public static double getGrowthCostMaxMultiplier() {
        return getDouble(GROWTH_COST_MAX_MULTIPLIER, 0.5);
    }

    public static double getOutOfCombatGrowthMultiplier() {
        return getDouble(OUT_OF_COMBAT_GROWTH_PERCENT, 10.0) / 100.0;
    }

    public static double getVigorActivationThresholdPercent() {
        return getDouble(VIGOR_ACTIVATION_THRESHOLD_PERCENT, 35.0);
    }

    public static double getVigorShutoffThresholdPercent() {
        return getDouble(VIGOR_SHUTOFF_THRESHOLD_PERCENT, 35.0);
    }

    public static double getVigorFlickerGuardPoints() {
        return getDouble(VIGOR_FLICKER_GUARD_POINTS, 5.0);
    }

    public static double getVigorDrainPercentPerSecond() {
        return getDouble(VIGOR_DRAIN_PERCENT_PER_SECOND, 1.0);
    }

    public static double getVigorDamageReduction() {
        return getDouble(VIGOR_DAMAGE_REDUCTION_PERCENT, 15.0) / 100.0;
    }

    public static double getVigorMovementSpeedBonus() {
        return getDouble(VIGOR_MOVEMENT_SPEED_PERCENT, 10.0) / 100.0;
    }

    public static double getMaxDamageReductionCap() {
        return getDouble(MAX_DAMAGE_REDUCTION_CAP_PERCENT, 50.0) / 100.0;
    }

    public static double getMaxMovementSpeedCap() {
        return getDouble(MAX_MOVEMENT_SPEED_CAP_PERCENT, 50.0) / 100.0;
    }

    public static double getMaxOffenseBonusCap() {
        return getDouble(MAX_OFFENSE_BONUS_CAP_PERCENT, 100.0) / 100.0;
    }

    public static int getImpactMaxRings() {
        return getInt(IMPACT_MAX_RINGS, 5);
    }

    public static int getImpactHitsPerRing() {
        return getInt(IMPACT_HITS_PER_RING, 10);
    }

    public static double getImpactCostPercentPerRing() {
        return getDouble(IMPACT_COST_PERCENT_PER_RING, 0.5);
    }

    public static double getImpactFlickerGuardPoints() {
        return getDouble(IMPACT_FLICKER_GUARD_POINTS, 5.0);
    }

    public static double getImpactRingThresholdPercent(int ringIndex) {
        return switch (ringIndex) {
            case 1 -> getDouble(IMPACT_RING_1_THRESHOLD_PERCENT, 50.0);
            case 2 -> getDouble(IMPACT_RING_2_THRESHOLD_PERCENT, 62.5);
            case 3 -> getDouble(IMPACT_RING_3_THRESHOLD_PERCENT, 75.0);
            case 4 -> getDouble(IMPACT_RING_4_THRESHOLD_PERCENT, 85.0);
            case 5 -> getDouble(IMPACT_RING_5_THRESHOLD_PERCENT, 95.0);
            default -> 100.0;
        };
    }

    public static double getImpactMultiplier(int activeRings) {
        return switch (activeRings) {
            case 1 -> getDouble(IMPACT_RING_1_MULTIPLIER, 1.3);
            case 2 -> getDouble(IMPACT_RING_2_MULTIPLIER, 1.7);
            case 3 -> getDouble(IMPACT_RING_3_MULTIPLIER, 2.2);
            case 4 -> getDouble(IMPACT_RING_4_MULTIPLIER, 3.0);
            case 5 -> getDouble(IMPACT_RING_5_MULTIPLIER, 4.0);
            default -> 1.0;
        };
    }
}
