package it.bitrule.clgarde.listener;

import it.bitrule.clgarde.component.ClassAttributes;
import it.bitrule.clgarde.component.User;
import it.bitrule.clgarde.manager.UserManager;
import it.bitrule.clgarde.registry.ClassRegistry;
import it.bitrule.clgarde.usecase.ApplyMovementAttributesUseCase;
import lombok.NonNull;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class PlayerMoveListener implements Listener {

    private final @NonNull ApplyMovementAttributesUseCase applyMovementAttributesUseCase;
    private final @NonNull ClassRegistry classRegistry;
    private final @NonNull UserManager userManager;

    public PlayerMoveListener(
            final @NonNull ApplyMovementAttributesUseCase applyMovementAttributesUseCase,
            final @NonNull ClassRegistry classRegistry,
            final @NonNull UserManager userManager
    ) {
        this.applyMovementAttributesUseCase = applyMovementAttributesUseCase;
        this.classRegistry = classRegistry;
        this.userManager = userManager;
    }

    @EventHandler
    public void onPlayerMoveEvent(final @NonNull PlayerMoveEvent event) {
        final Player player = event.getPlayer();
        if (!player.isConnected()) return;

        final Location from = event.getFrom();
        final Location to = event.getTo();

        if (from.getBlockX() == to.getBlockX() && from.getBlockY() == to.getBlockY() && from.getBlockZ() == to.getBlockZ()) return;

        final User user = this.userManager.getIfPresent(player.getUniqueId());
        if (user == null) return;

        final String selectedClassId = user.getSelectedClassId();
        if (selectedClassId == null) return;

        final ClassAttributes classAttributes = this.classRegistry.findById(selectedClassId);
        if (classAttributes == null) return;

        this.applyMovementAttributesUseCase.execute(player, classAttributes);
    }
}