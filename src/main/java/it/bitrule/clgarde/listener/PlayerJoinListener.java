package it.bitrule.clgarde.listener;

import it.bitrule.clgarde.component.User;
import it.bitrule.clgarde.manager.UserManager;
import lombok.NonNull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class PlayerJoinListener implements Listener {

    private final @NonNull UserManager userManager;

    public PlayerJoinListener(final @NonNull UserManager userManager) {
        this.userManager = userManager;
    }

    @EventHandler
    public void onPlayerJoinEvent(final @NonNull PlayerJoinEvent ev) {
        final Player player = ev.getPlayer();
        if (!player.isConnected()) return;

        this.userManager.add(new User(player.getName(), player.getUniqueId()));
    }
}