package com.resolve.resolve.capability;

import com.resolve.resolve.config.ResolveConfig;
import net.minecraft.nbt.CompoundTag;

public class PlayerResolveData {
    private double currentResolve;
    private double maxResolve;
    private double lockedResolve = 0.0;
    private double growthProgress = 0.0;
    private int inCombatTicks = 0;

    private boolean vigorActive = false;
    private boolean vigorFlickerLocked = false;
    private boolean conduitActive = false;
    private boolean ascendancyActive = false;
    private boolean graveyardActive = false;
    private boolean innerWorldActive = false;

    private boolean dirty = true;

    public PlayerResolveData() {
        this.maxResolve = ResolveConfig.getStartingMaxResolve();
        this.currentResolve = this.maxResolve;
    }

    public double getCurrentResolve() {
        return currentResolve;
    }

    public void setCurrentResolve(double currentResolve) {
        double clamped = Math.max(0.0, Math.min(currentResolve, getEffectiveMaxResolve()));
        if (Math.abs(this.currentResolve - clamped) > 1.0E-6) {
            this.currentResolve = clamped;
            updateVigorFlickerLock();
            this.dirty = true;
        }
    }

    public double getMaxResolve() {
        return maxResolve;
    }

    public void setMaxResolve(double maxResolve) {
        double startingMax = ResolveConfig.getStartingMaxResolve();
        double hardMax = ResolveConfig.getHardMaxResolve();
        double clamped = Math.max(startingMax, Math.min(maxResolve, hardMax));
        if (Math.abs(this.maxResolve - clamped) > 1.0E-6) {
            this.maxResolve = clamped;
            if (this.maxResolve >= hardMax) {
                this.growthProgress = 0.0;
            }
            this.currentResolve = Math.min(this.currentResolve, getEffectiveMaxResolve());
            updateVigorFlickerLock();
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
            updateVigorFlickerLock();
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
        inCombatTicks = ResolveConfig.getCombatTimeoutTicks();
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
        double hardMax = ResolveConfig.getHardMaxResolve();
        if (countForGrowth && maxResolve < hardMax) {
            double multiplier = isInCombat() ? 1.0 : ResolveConfig.getOutOfCombatGrowthMultiplier();
            addGrowthFromSpending(amount * multiplier);
        }
        return true;
    }

    private void addGrowthFromSpending(double effectiveSpent) {
        double hardMax = ResolveConfig.getHardMaxResolve();
        growthProgress += effectiveSpent;
        while (maxResolve < hardMax) {
            double required = getGrowthCostForNextPoint();
            if (growthProgress < required) {
                break;
            }
            growthProgress -= required;
            maxResolve = Math.min(hardMax, maxResolve + 1.0);
            dirty = true;
        }
        if (maxResolve >= hardMax) {
            growthProgress = 0.0;
        }
    }

    public double getGrowthCostForNextPoint() {
        return Math.max(1.0E-6, maxResolve * ResolveConfig.getGrowthCostMaxMultiplier());
    }

    public void regenerate(float healthRatio) {
        double effectiveMax = getEffectiveMaxResolve();
        if (currentResolve >= effectiveMax) {
            return;
        }
        double percentPerSecond = isInCombat()
                ? ResolveConfig.getCombatRegenPercentPerSecond()
                : ResolveConfig.getPassiveRegenPercentPerSecond();
        if (healthRatio <= ResolveConfig.getLowHealthThreshold()) {
            percentPerSecond += ResolveConfig.getLowHealthBonusPercentPerSecond();
        }
        double regenPerTick = (maxResolve * (percentPerSecond / 100.0)) / 20.0;
        setCurrentResolve(currentResolve + regenPerTick);
    }

    public void tick(float healthRatio) {
        tickCombat();
        updateVigorFlickerLock();

        if (vigorActive && isBelowVigorShutoffThreshold()) {
            shutOffVigorFromLowResolve();
        }

        if (vigorActive) {
            double drainPerTick = (maxResolve * (ResolveConfig.getVigorDrainPercentPerSecond() / 100.0)) / 20.0;
            if (!spendResolve(drainPerTick, true)) {
                shutOffVigorFromLowResolve();
            }
        }

        regenerate(healthRatio);
        updateVigorFlickerLock();

        if (vigorActive && isBelowVigorShutoffThreshold()) {
            shutOffVigorFromLowResolve();
        }
    }

    private boolean isBelowVigorShutoffThreshold() {
        return getEffectiveMaxResolve() <= 0.0
                || getResolvePercentage() * 100.0 < ResolveConfig.getVigorShutoffThresholdPercent();
    }

    public double getRequiredVigorActivationPercent() {
        double activation = ResolveConfig.getVigorActivationThresholdPercent();
        if (vigorFlickerLocked) {
            double guard = Math.min(100.0, ResolveConfig.getVigorShutoffThresholdPercent() + ResolveConfig.getVigorFlickerGuardPoints());
            return Math.max(activation, guard);
        }
        return activation;
    }

    public boolean canActivateVigor() {
        return getEffectiveMaxResolve() > 0.0
                && getResolvePercentage() * 100.0 + 1.0E-6 >= getRequiredVigorActivationPercent();
    }

    public boolean toggleVigor() {
        if (vigorActive) {
            setVigorActive(false);
            return true;
        }
        if (canActivateVigor()) {
            setVigorActive(true);
            vigorFlickerLocked = false;
            return true;
        }
        return false;
    }

    private void shutOffVigorFromLowResolve() {
        setVigorActive(false);
        if (!vigorFlickerLocked) {
            vigorFlickerLocked = true;
            dirty = true;
        }
    }

    private void updateVigorFlickerLock() {
        if (vigorFlickerLocked && getEffectiveMaxResolve() > 0.0) {
            double recoveryThreshold = getRequiredVigorActivationPercent();
            if (getResolvePercentage() * 100.0 + 1.0E-6 >= recoveryThreshold) {
                vigorFlickerLocked = false;
            }
        }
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
        vigorFlickerLocked = false;
        setConduitActive(false);
        setAscendancyActive(false);
        setGraveyardActive(false);
        setInnerWorldActive(false);
    }

    public void onDeath() {
        this.inCombatTicks = 0;
        this.lockedResolve = 0.0;
        deactivateAllToggles();
        this.dirty = true;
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
        double startingMax = ResolveConfig.getStartingMaxResolve();
        double hardMax = ResolveConfig.getHardMaxResolve();
        this.maxResolve = Math.max(startingMax, Math.min(other.maxResolve, hardMax));
        this.growthProgress = this.maxResolve >= hardMax ? 0.0 : other.growthProgress;
        this.lockedResolve = wasDeath ? 0.0 : other.lockedResolve;
        this.currentResolve = Math.min(other.currentResolve, getEffectiveMaxResolve());

        if (wasDeath) {
            onDeath();
        } else {
            this.inCombatTicks = other.inCombatTicks;
            this.vigorActive = other.vigorActive;
            this.vigorFlickerLocked = other.vigorFlickerLocked;
            this.conduitActive = other.conduitActive;
            this.ascendancyActive = other.ascendancyActive;
            this.graveyardActive = other.graveyardActive;
            this.innerWorldActive = other.innerWorldActive;
            this.dirty = true;
        }
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("CurrentResolve", currentResolve);
        tag.putDouble("MaxResolve", maxResolve);
        tag.putDouble("LockedResolve", lockedResolve);
        tag.putDouble("GrowthProgress", growthProgress);
        tag.putInt("InCombatTicks", inCombatTicks);
        tag.putBoolean("VigorActive", vigorActive);
        tag.putBoolean("VigorFlickerLocked", vigorFlickerLocked);
        tag.putBoolean("ConduitActive", conduitActive);
        tag.putBoolean("AscendancyActive", ascendancyActive);
        tag.putBoolean("GraveyardActive", graveyardActive);
        tag.putBoolean("InnerWorldActive", innerWorldActive);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        double startingMax = ResolveConfig.getStartingMaxResolve();
        double hardMax = ResolveConfig.getHardMaxResolve();
        this.maxResolve = tag.contains("MaxResolve")
                ? Math.max(startingMax, Math.min(tag.getDouble("MaxResolve"), hardMax))
                : startingMax;
        this.lockedResolve = tag.contains("LockedResolve")
                ? Math.max(0.0, Math.min(tag.getDouble("LockedResolve"), this.maxResolve))
                : 0.0;
        this.currentResolve = tag.contains("CurrentResolve")
                ? Math.max(0.0, Math.min(tag.getDouble("CurrentResolve"), getEffectiveMaxResolve()))
                : getEffectiveMaxResolve();
        this.growthProgress = Math.max(0.0, tag.getDouble("GrowthProgress"));
        this.inCombatTicks = Math.max(0, tag.getInt("InCombatTicks"));
        this.vigorActive = tag.getBoolean("VigorActive");
        this.vigorFlickerLocked = tag.getBoolean("VigorFlickerLocked");
        this.conduitActive = tag.getBoolean("ConduitActive");
        this.ascendancyActive = tag.getBoolean("AscendancyActive");
        this.graveyardActive = tag.getBoolean("GraveyardActive");
        this.innerWorldActive = tag.getBoolean("InnerWorldActive");
        this.dirty = true;
    }
}
