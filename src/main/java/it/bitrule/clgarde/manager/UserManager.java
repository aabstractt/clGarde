package it.bitrule.clgarde.manager;

import it.bitrule.clgarde.component.User;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class UserManager {

    private final @NonNull Map<String, UUID> namesToIds = new ConcurrentHashMap<>();
    private final @NonNull Map<UUID, User> entries = new ConcurrentHashMap<>();

    public @Nullable User getIfPresent(final @NonNull UUID id) {
        return this.entries.get(id);
    }

    public void add(final @NonNull User user) {
        final UUID id = user.getId();
        this.namesToIds.put(user.getName().toLowerCase(), id);
        this.entries.put(id, user);
    }

    public void delete(final @NonNull UUID id) {
        final User user = this.entries.remove(id);
        if (user == null) return;

        this.namesToIds.remove(user.getName().toLowerCase());
    }
}