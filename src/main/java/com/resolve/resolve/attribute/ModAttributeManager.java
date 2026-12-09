package com.resolve.resolve.attribute;

import com.resolve.resolve.capability.PlayerResolveData;
import com.resolve.resolve.config.ResolveConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.UUID;

public final class ModAttributeManager {
    private static final UUID DAMAGE_REDUCTION_UUID = UUID.fromString("8f3a1c2d-7b4e-4d9a-9e1f-2a3b4c5d6e7f");
    private static final String DAMAGE_REDUCTION_NAME = "resolve.mod_damage_reduction";

    private static final UUID MOVEMENT_SPEED_UUID = UUID.fromString("4c7e2b91-3a5d-4f82-8c1e-6d9a0b2c3d4e");
    private static final String MOVEMENT_SPEED_NAME = "resolve.mod_movement_speed";

    private static final UUID OFFENSE_BONUS_UUID = UUID.fromString("9b2d4f6a-1e8c-4a3b-b5d7-0c2e4f6a8b1d");
    private static final String OFFENSE_BONUS_NAME = "resolve.mod_offense_bonus";

    private ModAttributeManager() {
    }

    public static void syncPlayerModifiers(ServerPlayer player, PlayerResolveData data) {
        double damageReduction = 0.0;
        double movementSpeed = 0.0;
        double offenseBonus = 0.0;

        if (data.isVigorActive()) {
            damageReduction += ResolveConfig.getVigorDamageReduction();
            movementSpeed += ResolveConfig.getVigorMovementSpeedBonus();
        }

        double cappedDamageReduction = Math.max(0.0, Math.min(damageReduction, ResolveConfig.getMaxDamageReductionCap()));
        double cappedMovementSpeed = Math.max(0.0, Math.min(movementSpeed, ResolveConfig.getMaxMovementSpeedCap()));
        double cappedOffenseBonus = Math.max(0.0, Math.min(offenseBonus, ResolveConfig.getMaxOffenseBonusCap()));

        applyModifier(
                player.getAttribute(ModAttributes.DAMAGE_REDUCTION.get()),
                DAMAGE_REDUCTION_UUID,
                DAMAGE_REDUCTION_NAME,
                cappedDamageReduction,
                AttributeModifier.Operation.ADDITION
        );

        applyModifier(
                player.getAttribute(Attributes.MOVEMENT_SPEED),
                MOVEMENT_SPEED_UUID,
                MOVEMENT_SPEED_NAME,
                cappedMovementSpeed,
                AttributeModifier.Operation.MULTIPLY_BASE
        );

        applyModifier(
                player.getAttribute(Attributes.ATTACK_DAMAGE),
                OFFENSE_BONUS_UUID,
                OFFENSE_BONUS_NAME,
                cappedOffenseBonus,
                AttributeModifier.Operation.MULTIPLY_BASE
        );
    }

    private static void applyModifier(AttributeInstance instance, UUID uuid, String name,
                                      double amount, AttributeModifier.Operation operation) {
        if (instance == null) {
            return;
        }
        AttributeModifier existing = instance.getModifier(uuid);
        if (amount <= 1.0E-6) {
            if (existing != null) {
                instance.removeModifier(uuid);
            }
            return;
        }
        if (existing != null && existing.getOperation() == operation && Math.abs(existing.getAmount() - amount) <= 1.0E-6) {
            return;
        }
        if (existing != null) {
            instance.removeModifier(uuid);
        }
        instance.addTransientModifier(new AttributeModifier(uuid, name, amount, operation));
    }

    public static double getEffectiveDamageReduction(ServerPlayer player) {
        Attribute attr = ModAttributes.DAMAGE_REDUCTION.get();
        double value = player.getAttributeValue(attr);
        return Math.max(0.0, Math.min(value, ResolveConfig.getMaxDamageReductionCap()));
    }
}
