package com.resolve.resolve.client;

public final class ClientResolveState {
    private static double currentResolve = 100.0;
    private static double maxResolve = 100.0;
    private static double lockedResolve = 0.0;
    private static boolean inCombat = false;
    private static boolean vigorActive = false;
    private static boolean conduitActive = false;
    private static boolean ascendancyActive = false;
    private static boolean graveyardActive = false;
    private static boolean innerWorldActive = false;
    private static int impactRings = 0;
    private static int activeImpactRings = 0;
    private static int impactHitProgress = 0;

    private ClientResolveState() {
    }

    public static void update(double currentResolve, double maxResolve, double lockedResolve,
                              boolean inCombat, boolean vigorActive, boolean conduitActive,
                              boolean ascendancyActive, boolean graveyardActive, boolean innerWorldActive,
                              int impactRings, int activeImpactRings, int impactHitProgress) {
        ClientResolveState.currentResolve = currentResolve;
        ClientResolveState.maxResolve = maxResolve;
        ClientResolveState.lockedResolve = lockedResolve;
        ClientResolveState.inCombat = inCombat;
        ClientResolveState.vigorActive = vigorActive;
        ClientResolveState.conduitActive = conduitActive;
        ClientResolveState.ascendancyActive = ascendancyActive;
        ClientResolveState.graveyardActive = graveyardActive;
        ClientResolveState.innerWorldActive = innerWorldActive;
        ClientResolveState.impactRings = impactRings;
        ClientResolveState.activeImpactRings = activeImpactRings;
        ClientResolveState.impactHitProgress = impactHitProgress;
    }

    public static double getCurrentResolve() {
        return currentResolve;
    }

    public static double getMaxResolve() {
        return maxResolve;
    }

    public static double getLockedResolve() {
        return lockedResolve;
    }

    public static double getEffectiveMaxResolve() {
        return Math.max(0.0, maxResolve - lockedResolve);
    }

    public static boolean isInCombat() {
        return inCombat;
    }

    public static boolean isVigorActive() {
        return vigorActive;
    }

    public static boolean isConduitActive() {
        return conduitActive;
    }

    public static boolean isAscendancyActive() {
        return ascendancyActive;
    }

    public static boolean isGraveyardActive() {
        return graveyardActive;
    }

    public static boolean isInnerWorldActive() {
        return innerWorldActive;
    }

    public static int getImpactRings() {
        return impactRings;
    }

    public static int getActiveImpactRings() {
        return activeImpactRings;
    }

    public static int getImpactHitProgress() {
        return impactHitProgress;
    }
}
