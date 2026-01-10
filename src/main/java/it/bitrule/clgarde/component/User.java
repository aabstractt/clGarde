package it.bitrule.clgarde.component;

import lombok.Data;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Data
public final class User {

    private final @NonNull String name;
    private final @NonNull UUID id;

    /**
     * The id of the currently selected class.
     * This is null if the user has no class selected.
     */
    private @Nullable String selectedClassId = null;
    /**
     * The last time the player attacked.
     * This is used to calculate the attack cooldown.
     */
    private long lastAttackTime = 0L;

    public boolean shouldCancelAttack(final double countdown) {
        if (countdown == 1.0) return false;

        final long now = System.currentTimeMillis();
        if ((countdown * 1000) > now - this.lastAttackTime) return true;

        this.lastAttackTime = now;

        return true;
    }
}