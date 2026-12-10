package com.resolve.resolve.network;

import com.resolve.resolve.capability.PlayerResolveData;
import com.resolve.resolve.client.ClientResolveState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class SyncResolvePacket {
    private final double currentResolve;
    private final double maxResolve;
    private final double lockedResolve;
    private final boolean inCombat;
    private final boolean vigorActive;
    private final boolean conduitActive;
    private final boolean ascendancyActive;
    private final boolean graveyardActive;
    private final boolean innerWorldActive;
    private final int impactRings;
    private final int activeImpactRings;
    private final int impactHitProgress;

    public SyncResolvePacket(PlayerResolveData data) {
        this.currentResolve = data.getCurrentResolve();
        this.maxResolve = data.getMaxResolve();
        this.lockedResolve = data.getLockedResolve();
        this.inCombat = data.isInCombat();
        this.vigorActive = data.isVigorActive();
        this.conduitActive = data.isConduitActive();
        this.ascendancyActive = data.isAscendancyActive();
        this.graveyardActive = data.isGraveyardActive();
        this.innerWorldActive = data.isInnerWorldActive();
        this.impactRings = data.getImpactRings();
        this.activeImpactRings = data.getActiveImpactRings();
        this.impactHitProgress = data.getImpactHitProgress();
    }

    private SyncResolvePacket(double currentResolve, double maxResolve, double lockedResolve,
                              boolean inCombat, boolean vigorActive, boolean conduitActive,
                              boolean ascendancyActive, boolean graveyardActive, boolean innerWorldActive,
                              int impactRings, int activeImpactRings, int impactHitProgress) {
        this.currentResolve = currentResolve;
        this.maxResolve = maxResolve;
        this.lockedResolve = lockedResolve;
        this.inCombat = inCombat;
        this.vigorActive = vigorActive;
        this.conduitActive = conduitActive;
        this.ascendancyActive = ascendancyActive;
        this.graveyardActive = graveyardActive;
        this.innerWorldActive = innerWorldActive;
        this.impactRings = impactRings;
        this.activeImpactRings = activeImpactRings;
        this.impactHitProgress = impactHitProgress;
    }

    public static void encode(SyncResolvePacket msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.currentResolve);
        buf.writeDouble(msg.maxResolve);
        buf.writeDouble(msg.lockedResolve);
        buf.writeBoolean(msg.inCombat);
        buf.writeBoolean(msg.vigorActive);
        buf.writeBoolean(msg.conduitActive);
        buf.writeBoolean(msg.ascendancyActive);
        buf.writeBoolean(msg.graveyardActive);
        buf.writeBoolean(msg.innerWorldActive);
        buf.writeInt(msg.impactRings);
        buf.writeInt(msg.activeImpactRings);
        buf.writeInt(msg.impactHitProgress);
    }

    public static SyncResolvePacket decode(FriendlyByteBuf buf) {
        return new SyncResolvePacket(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readBoolean(),
                buf.readInt(),
                buf.readInt(),
                buf.readInt()
        );
    }

    public static void handle(SyncResolvePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> ClientResolveState.update(
                msg.currentResolve,
                msg.maxResolve,
                msg.lockedResolve,
                msg.inCombat,
                msg.vigorActive,
                msg.conduitActive,
                msg.ascendancyActive,
                msg.graveyardActive,
                msg.innerWorldActive,
                msg.impactRings,
                msg.activeImpactRings,
                msg.impactHitProgress
        ));
        ctx.setPacketHandled(true);
    }
}
