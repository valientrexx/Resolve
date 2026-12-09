package com.resolve.resolve.event;

import com.resolve.resolve.ResolveMod;
import com.resolve.resolve.capability.PlayerResolveData;
import com.resolve.resolve.capability.PlayerResolveProvider;
import com.resolve.resolve.network.ModNetworking;
import com.resolve.resolve.network.SyncResolvePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ResolveMod.MOD_ID)
public class ResolveEvents {

    @Mod.EventBusSubscriber(modid = ResolveMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
            event.register(PlayerResolveData.class);
        }
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            if (!event.getObject().getCapability(PlayerResolveProvider.RESOLVE_DATA).isPresent()) {
                PlayerResolveProvider provider = new PlayerResolveProvider();
                event.addCapability(PlayerResolveProvider.ID, provider);
                event.addListener(provider::invalidate);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player clone = event.getEntity();

        original.reviveCaps();
        try {
            original.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(oldData ->
                    clone.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(newData ->
                            newData.copyFrom(oldData, event.isWasDeath())));
        } finally {
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            syncToClient(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            syncToClient(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            syncToClient(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        serverPlayer.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
            data.tickCombat();
            float healthRatio = serverPlayer.getMaxHealth() > 0.0F
                    ? serverPlayer.getHealth() / serverPlayer.getMaxHealth()
                    : 1.0F;
            data.regenerate(healthRatio);

            if (data.consumeDirty()) {
                ModNetworking.sendToPlayer(new SyncResolvePacket(data), serverPlayer);
            }
        });
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        Entity attacker = event.getSource().getEntity();

        if (target instanceof ServerPlayer serverPlayer && attacker instanceof LivingEntity && attacker != serverPlayer) {
            serverPlayer.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(PlayerResolveData::triggerCombat);
        }

        if (attacker instanceof ServerPlayer serverPlayer && target != serverPlayer && !target.isInvulnerable()) {
            if (target instanceof Enemy || target.getLastHurtByMob() != null) {
                serverPlayer.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(PlayerResolveData::triggerCombat);
            }
        }
    }

    public static void syncToClient(ServerPlayer player) {
        player.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
            data.consumeDirty();
            ModNetworking.sendToPlayer(new SyncResolvePacket(data), player);
        });
    }
}
