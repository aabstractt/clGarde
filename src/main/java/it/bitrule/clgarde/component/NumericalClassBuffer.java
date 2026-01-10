package it.bitrule.clgarde.component;

import lombok.NonNull;
import org.bukkit.configuration.ConfigurationSection;

public record NumericalClassBuffer(
        @NonNull BufferCondition condition,
        double value
) {

    public static @NonNull NumericalClassBuffer fromConfig(final @NonNull ConfigurationSection section) {
        final String condition = section.getString("condition");
        if (condition == null || condition.isBlank()) {
            throw new IllegalStateException("Could not find the condition in the numerical buff section");
        }

        return new NumericalClassBuffer(
                BufferCondition.valueOf(condition),
                section.getDouble("value", 0.0)
        );
    }
}