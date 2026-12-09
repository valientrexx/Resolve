package com.resolve.resolve.client;

import com.resolve.resolve.ResolveMod;
import com.resolve.resolve.network.ModNetworking;
import com.resolve.resolve.network.ToggleVigorPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ResolveMod.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        while (ModKeybinds.TOGGLE_VIGOR.consumeClick()) {
            ModNetworking.sendToServer(new ToggleVigorPacket());
        }
    }
}
