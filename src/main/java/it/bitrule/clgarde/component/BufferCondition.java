package it.bitrule.clgarde.component;

import lombok.NonNull;
import org.bukkit.entity.Player;

import java.util.function.Predicate;

public enum BufferCondition {
    ALWAYS((player) -> true),
    CROUCHING(Player::isSneaking),
    HEALTH_BELOW_50((player) -> player.getHealth() / player.getMaxHealth() < 0.5),
    HEALTH_BELOW_25((player) -> player.getHealth() / player.getMaxHealth() < 0.25),
    HEALTH_ABOVE_75((player) -> player.getHealth() / player.getMaxHealth() > 0.75);

    private final @NonNull Predicate<Player> predicate;

    BufferCondition(final @NonNull Predicate<Player> predicate) {
        this.predicate = predicate;
    }

    public boolean test(final @NonNull Player player) {
        return this.predicate.test(player);
    }
}