package it.bitrule.clgarde.component;

import lombok.NonNull;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public record MovementClassBuffer(
        @NonNull BufferCondition condition,
        double crouchSpeed,
        double normalSpeed
) {

    public double value(final @NonNull Player player) {
        if (!this.condition.test(player)) return 0.0d;

        return player.isSneaking() ? this.crouchSpeed : this.normalSpeed;
    }

    public static @NonNull MovementClassBuffer fromConfig(final @NonNull ConfigurationSection section) {
        final String condition = section.getString("condition");
        if (condition == null || condition.isBlank()) {
            throw new IllegalStateException("Could not find the condition in the movement buff section");
        }

        return new MovementClassBuffer(
                BufferCondition.valueOf(condition),
                section.getDouble("crouch_speed", 1.0),
                section.getDouble("normal_speed", 1.0)
        );
    }
}