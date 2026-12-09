package com.resolve.resolve.capability;

import net.minecraft.nbt.CompoundTag;

public class PlayerResolveData {
    public static final double STARTING_MAX_RESOLVE = 100.0;
    public static final double HARD_MAX_RESOLVE = 1000.0;
    public static final double PASSIVE_REGEN_PER_TICK = 0.05;
    public static final double COMBAT_REGEN_PER_TICK = 0.15;
    public static final double LOW_HEALTH_BONUS_PER_TICK = 0.05;
    public static final float LOW_HEALTH_THRESHOLD = 0.35F;
    public static final double OUT_OF_COMBAT_GROWTH_MULTIPLIER = 0.25;
    public static final int COMBAT_TIMEOUT_TICKS = 200;

    private double currentResolve = STARTING_MAX_RESOLVE;
    private double maxResolve = STARTING_MAX_RESOLVE;
    private double lockedResolve = 0.0;
    private double growthProgress = 0.0;
    private int inCombatTicks = 0;

    private boolean vigorActive = false;
    private boolean conduitActive = false;
    private boolean ascendancyActive = false;
    private boolean graveyardActive = false;
    private boolean innerWorldActive = false;

    private boolean dirty = true;

    public double getCurrentResolve() {
        return currentResolve;
    }

    public void setCurrentResolve(double currentResolve) {
        double clamped = Math.max(0.0, Math.min(currentResolve, getEffectiveMaxResolve()));
        if (Math.abs(this.currentResolve - clamped) > 1.0E-6) {
            this.currentResolve = clamped;
            this.dirty = true;
        }
    }

    public double getMaxResolve() {
        return maxResolve;
    }

    public void setMaxResolve(double maxResolve) {
        double clamped = Math.max(STARTING_MAX_RESOLVE, Math.min(maxResolve, HARD_MAX_RESOLVE));
        if (Math.abs(this.maxResolve - clamped) > 1.0E-6) {
            this.maxResolve = clamped;
            this.currentResolve = Math.min(this.currentResolve, getEffectiveMaxResolve());
            this.dirty = true;
        }
    }

    public double getLockedResolve() {
        return lockedResolve;
    }

    public void setLockedResolve(double lockedResolve) {
        double clamped = Math.max(0.0, Math.min(lockedResolve, maxResolve));
        if (Math.abs(this.lockedResolve - clamped) > 1.0E-6) {
            this.lockedResolve = clamped;
            this.currentResolve = Math.min(this.currentResolve, getEffectiveMaxResolve());
            this.dirty = true;
        }
    }

    public double getEffectiveMaxResolve() {
        return Math.max(0.0, maxResolve - lockedResolve);
    }

    public double getResolvePercentage() {
        double effectiveMax = getEffectiveMaxResolve();
        if (effectiveMax <= 0.0) {
            return 0.0;
        }
        return currentResolve / effectiveMax;
    }

    public double getGrowthProgress() {
        return growthProgress;
    }

    public int getInCombatTicks() {
        return inCombatTicks;
    }

    public boolean isInCombat() {
        return inCombatTicks > 0;
    }

    public void triggerCombat() {
        if (inCombatTicks <= 0) {
            dirty = true;
        }
        inCombatTicks = COMBAT_TIMEOUT_TICKS;
    }

    public void tickCombat() {
        if (inCombatTicks > 0) {
            inCombatTicks--;
            if (inCombatTicks == 0) {
                dirty = true;
            }
        }
    }

    public boolean spendResolve(double amount, boolean countForGrowth) {
        if (amount <= 0.0) {
            return true;
        }
        if (currentResolve < amount) {
            return false;
        }
        setCurrentResolve(currentResolve - amount);
        if (countForGrowth && maxResolve < HARD_MAX_RESOLVE) {
            double multiplier = isInCombat() ? 1.0 : OUT_OF_COMBAT_GROWTH_MULTIPLIER;
            addGrowthFromSpending(amount * multiplier);
        }
        return true;
    }

    private void addGrowthFromSpending(double effectiveSpent) {
        growthProgress += effectiveSpent;
        while (maxResolve < HARD_MAX_RESOLVE) {
            double required = getGrowthCostForNextPoint();
            if (growthProgress < required) {
                break;
            }
            growthProgress -= required;
            maxResolve = Math.min(HARD_MAX_RESOLVE, maxResolve + 1.0);
            dirty = true;
        }
        if (maxResolve >= HARD_MAX_RESOLVE) {
            growthProgress = 0.0;
        }
    }

    public double getGrowthCostForNextPoint() {
        return 20.0 + (maxResolve - STARTING_MAX_RESOLVE) * 0.1;
    }

    public void regenerate(float healthRatio) {
        double effectiveMax = getEffectiveMaxResolve();
        if (currentResolve >= effectiveMax) {
            return;
        }
        double regen = isInCombat() ? COMBAT_REGEN_PER_TICK : PASSIVE_REGEN_PER_TICK;
        if (healthRatio <= LOW_HEALTH_THRESHOLD) {
            regen += LOW_HEALTH_BONUS_PER_TICK;
        }
        setCurrentResolve(currentResolve + regen);
    }

    public boolean isVigorActive() {
        return vigorActive;
    }

    public void setVigorActive(boolean vigorActive) {
        if (this.vigorActive != vigorActive) {
            this.vigorActive = vigorActive;
            this.dirty = true;
        }
    }

    public boolean isConduitActive() {
        return conduitActive;
    }

    public void setConduitActive(boolean conduitActive) {
        if (this.conduitActive != conduitActive) {
            this.conduitActive = conduitActive;
            this.dirty = true;
        }
    }

    public boolean isAscendancyActive() {
        return ascendancyActive;
    }

    public void setAscendancyActive(boolean ascendancyActive) {
        if (this.ascendancyActive != ascendancyActive) {
            this.ascendancyActive = ascendancyActive;
            this.dirty = true;
        }
    }

    public boolean isGraveyardActive() {
        return graveyardActive;
    }

    public void setGraveyardActive(boolean graveyardActive) {
        if (this.graveyardActive != graveyardActive) {
            this.graveyardActive = graveyardActive;
            this.dirty = true;
        }
    }

    public boolean isInnerWorldActive() {
        return innerWorldActive;
    }

    public void setInnerWorldActive(boolean innerWorldActive) {
        if (this.innerWorldActive != innerWorldActive) {
            this.innerWorldActive = innerWorldActive;
            this.dirty = true;
        }
    }

    public void deactivateAllToggles() {
        setVigorActive(false);
        setConduitActive(false);
        setAscendancyActive(false);
        setGraveyardActive(false);
        setInnerWorldActive(false);
    }

    public boolean consumeDirty() {
        boolean wasDirty = dirty;
        dirty = false;
        return wasDirty;
    }

    public void markDirty() {
        dirty = true;
    }

    public void copyFrom(PlayerResolveData other, boolean wasDeath) {
        this.maxResolve = other.maxResolve;
        this.growthProgress = other.growthProgress;
        this.lockedResolve = wasDeath ? 0.0 : other.lockedResolve;
        this.currentResolve = Math.min(other.currentResolve, getEffectiveMaxResolve());

        if (wasDeath) {
            this.inCombatTicks = 0;
            deactivateAllToggles();
        } else {
            this.inCombatTicks = other.inCombatTicks;
            this.vigorActive = other.vigorActive;
            this.conduitActive = other.conduitActive;
            this.ascendancyActive = other.ascendancyActive;
            this.graveyardActive = other.graveyardActive;
            this.innerWorldActive = other.innerWorldActive;
        }
        this.dirty = true;
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("CurrentResolve", currentResolve);
        tag.putDouble("MaxResolve", maxResolve);
        tag.putDouble("LockedResolve", lockedResolve);
        tag.putDouble("GrowthProgress", growthProgress);
        tag.putInt("InCombatTicks", inCombatTicks);
        tag.putBoolean("VigorActive", vigorActive);
        tag.putBoolean("ConduitActive", conduitActive);
        tag.putBoolean("AscendancyActive", ascendancyActive);
        tag.putBoolean("GraveyardActive", graveyardActive);
        tag.putBoolean("InnerWorldActive", innerWorldActive);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        this.maxResolve = tag.contains("MaxResolve")
                ? Math.max(STARTING_MAX_RESOLVE, Math.min(tag.getDouble("MaxResolve"), HARD_MAX_RESOLVE))
                : STARTING_MAX_RESOLVE;
        this.lockedResolve = tag.contains("LockedResolve")
                ? Math.max(0.0, Math.min(tag.getDouble("LockedResolve"), this.maxResolve))
                : 0.0;
        this.currentResolve = tag.contains("CurrentResolve")
                ? Math.max(0.0, Math.min(tag.getDouble("CurrentResolve"), getEffectiveMaxResolve()))
                : getEffectiveMaxResolve();
        this.growthProgress = Math.max(0.0, tag.getDouble("GrowthProgress"));
        this.inCombatTicks = Math.max(0, tag.getInt("InCombatTicks"));
        this.vigorActive = tag.getBoolean("VigorActive");
        this.conduitActive = tag.getBoolean("ConduitActive");
        this.ascendancyActive = tag.getBoolean("AscendancyActive");
        this.graveyardActive = tag.getBoolean("GraveyardActive");
        this.innerWorldActive = tag.getBoolean("InnerWorldActive");
        this.dirty = true;
    }
}
