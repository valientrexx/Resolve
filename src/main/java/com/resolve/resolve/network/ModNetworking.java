package com.resolve.resolve.network;

import com.resolve.resolve.ResolveMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ResolveMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    public static void register() {
        CHANNEL.messageBuilder(SyncResolvePacket.class, packetId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncResolvePacket::encode)
                .decoder(SyncResolvePacket::decode)
                .consumerMainThread(SyncResolvePacket::handle)
                .add();

        CHANNEL.messageBuilder(ToggleVigorPacket.class, packetId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ToggleVigorPacket::encode)
                .decoder(ToggleVigorPacket::decode)
                .consumerMainThread(ToggleVigorPacket::handle)
                .add();
    }

    public static <MSG> void sendToPlayer(MSG message, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToServer(MSG message) {
        CHANNEL.sendToServer(message);
    }
}
