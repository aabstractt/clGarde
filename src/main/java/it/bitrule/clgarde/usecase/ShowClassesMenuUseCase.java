package it.bitrule.clgarde.usecase;

import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import it.bitrule.clgarde.component.ClassAttributes;
import it.bitrule.clgarde.component.User;
import it.bitrule.clgarde.manager.UserManager;
import it.bitrule.clgarde.registry.ClassRegistry;
import lombok.NonNull;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.Map;

public final class ShowClassesMenuUseCase {

    private final @NonNull ClassRegistry classRegistry;
    private final @NonNull UserManager userManager;

    private final @NonNull Component title;
    private final int rows;

    public ShowClassesMenuUseCase(
            final @NonNull ClassRegistry classRegistry,
            final @NonNull UserManager userManager,
            final @NonNull Component title,
            final int rows
    ) {
        this.classRegistry = classRegistry;
        this.userManager = userManager;
        this.title = title;
        this.rows = rows;
    }

    public void execute(final @NonNull Player player) {
        final User user = this.userManager.getIfPresent(player.getUniqueId());
        if (user == null) {
            throw new IllegalStateException("Could not find the user");
        }

        final Gui gui = Gui.gui()
                .title(this.title)
                .rows(this.rows)
                .create();

        for (final Map.Entry<String, ClassAttributes> entry : this.classRegistry.entries()) {
            final ClassAttributes classAttributes = entry.getValue();
            gui.setItem(
                    classAttributes.slot(),
                    new GuiItem(
                            classAttributes.icon(),
                            clickEvent -> {
                                user.setSelectedClassId(entry.getKey());

                                final double maxHealth = classAttributes.maxHealth();
                                if (maxHealth <= 0.0d) return;

                                if (player.getHealth() > maxHealth) player.setHealth(maxHealth);
                                player.setMaxHealth(maxHealth);

                                // TODO: Save the user at mongodb with an delay of 5 minutes.
                            }
                    )
            );
        }

        gui.open(player);
    }
}