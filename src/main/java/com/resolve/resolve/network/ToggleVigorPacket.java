package com.resolve.resolve.network;

import com.resolve.resolve.capability.PlayerResolveProvider;
import com.resolve.resolve.event.ResolveEvents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ToggleVigorPacket {
    public ToggleVigorPacket() {
    }

    public static void encode(ToggleVigorPacket msg, FriendlyByteBuf buf) {
    }

    public static ToggleVigorPacket decode(FriendlyByteBuf buf) {
        return new ToggleVigorPacket();
    }

    public static void handle(ToggleVigorPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender == null) {
                return;
            }
            sender.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
                if (data.toggleVigor()) {
                    ResolveEvents.syncToClient(sender);
                } else {
                    sender.displayClientMessage(Component.literal(String.format(
                            "Need %.0f%% Resolve to activate Vigor.",
                            data.getRequiredVigorActivationPercent()
                    )), true);
                }
            });
        });
        ctx.setPacketHandled(true);
    }
}
