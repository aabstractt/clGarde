package it.bitrule.clgarde.component;

import lombok.NonNull;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Map;

public record ClassAttributes(
        @NonNull List<NumericalClassBuffer> criticalChanceBuffers,
        @NonNull List<NumericalClassBuffer> resistanceBuffers,
        @NonNull List<MovementClassBuffer> movementBuffer,
        @NonNull Map<String, Double> weaponDamageMultipliers,

        double normalSpeed,
        double crouchSpeed,

        double maxHealth,
        double armorValue,
        double attackCooldown,
        double shieldDurability,
        double fallDamageReduction,

        int slot,
        @NonNull ItemStack icon
) { }