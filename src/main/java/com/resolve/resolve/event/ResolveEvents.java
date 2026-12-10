package com.resolve.resolve.event;

import com.resolve.resolve.ResolveMod;
import com.resolve.resolve.attribute.ModAttributeManager;
import com.resolve.resolve.capability.PlayerResolveData;
import com.resolve.resolve.capability.PlayerResolveProvider;
import com.resolve.resolve.network.ModNetworking;
import com.resolve.resolve.network.SyncResolvePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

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
        if (!serverPlayer.isAlive()) {
            return;
        }

        serverPlayer.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
            float healthRatio = serverPlayer.getMaxHealth() > 0.0F
                    ? serverPlayer.getHealth() / serverPlayer.getMaxHealth()
                    : 1.0F;
            data.tick(healthRatio);
            ModAttributeManager.syncPlayerModifiers(serverPlayer, data);

            if (data.consumeDirty()) {
                ModNetworking.sendToPlayer(new SyncResolvePacket(data), serverPlayer);
            }
        });
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            serverPlayer.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
                data.onDeath();
                syncToClient(serverPlayer);
            });
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        Entity attacker = event.getSource().getEntity();

        if (target instanceof ServerPlayer serverPlayer) {
            if (isHostileToPlayer(attacker, serverPlayer)) {
                serverPlayer.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(PlayerResolveData::triggerCombat);
            }
            if (event.getAmount() > 0.0F && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                double reduction = ModAttributeManager.getEffectiveDamageReduction(serverPlayer);
                if (reduction > 0.0) {
                    event.setAmount(event.getAmount() * (float) (1.0 - reduction));
                }
            }
        }

        if (attacker instanceof ServerPlayer serverPlayer
                && target != serverPlayer
                && event.getAmount() > 0.0F
                && !target.isInvulnerableTo(event.getSource())) {
            serverPlayer.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
                boolean hostileTarget = isHostileToPlayer(target, serverPlayer);
                if (hostileTarget) {
                    data.triggerCombat();
                }

                if (event.getSource().getDirectEntity() == serverPlayer) {
                    double impactMultiplier = data.applyImpactToAttack();
                    if (impactMultiplier > 1.0) {
                        event.setAmount(event.getAmount() * (float) impactMultiplier);
                    }
                }

                if (hostileTarget) {
                    data.recordImpactHostileHit();
                }
            });
        }
    }

    private static boolean isHostileToPlayer(@Nullable Entity entity, ServerPlayer player) {
        if (entity == null || entity == player) {
            return false;
        }
        if (entity instanceof Enemy) {
            return true;
        }
        return entity instanceof Mob mob && mob.getTarget() == player;
    }

    public static void syncToClient(ServerPlayer player) {
        player.getCapability(PlayerResolveProvider.RESOLVE_DATA).ifPresent(data -> {
            ModAttributeManager.syncPlayerModifiers(player, data);
            data.consumeDirty();
            ModNetworking.sendToPlayer(new SyncResolvePacket(data), player);
        });
    }
}
