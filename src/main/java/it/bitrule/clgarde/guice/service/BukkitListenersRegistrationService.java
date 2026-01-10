package it.bitrule.clgarde.guice.service;

import com.google.inject.Inject;
import it.bitrule.clgarde.command.ClassCommand;
import it.bitrule.clgarde.listener.EntityDamageByEntityListener;
import it.bitrule.clgarde.listener.EntityDamageListener;
import it.bitrule.clgarde.listener.PlayerJoinListener;
import it.bitrule.clgarde.listener.PlayerMoveListener;
import it.bitrule.clgarde.manager.UserManager;
import it.bitrule.clgarde.registry.ClassRegistry;
import it.bitrule.clgarde.usecase.ApplyMovementAttributesUseCase;
import it.bitrule.clgarde.usecase.ApplyShieldDamageUseCase;
import it.bitrule.clgarde.usecase.ShowClassesMenuUseCase;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import revxrsal.commands.Lamp;
import revxrsal.commands.bukkit.BukkitLamp;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

public final class BukkitListenersRegistrationService implements RegistrationService {

    private final @NonNull ApplyMovementAttributesUseCase applyMovementAttributesUseCase;
    private final @NonNull ApplyShieldDamageUseCase applyShieldDamageUseCase;
    private final @NonNull ShowClassesMenuUseCase showClassesMenuUseCase;
    private final @NonNull ClassRegistry classRegistry;
    private final @NonNull UserManager userManager;

    @Inject
    public BukkitListenersRegistrationService(
            final @NonNull ApplyMovementAttributesUseCase applyMovementAttributesUseCase,
            final @NonNull ApplyShieldDamageUseCase applyShieldDamageUseCase,
            final @NonNull ShowClassesMenuUseCase showClassesMenuUseCase,
            final @NonNull ClassRegistry classRegistry,
            final @NonNull UserManager userManager
    ) {
        this.applyMovementAttributesUseCase = applyMovementAttributesUseCase;
        this.applyShieldDamageUseCase = applyShieldDamageUseCase;
        this.showClassesMenuUseCase = showClassesMenuUseCase;
        this.classRegistry = classRegistry;
        this.userManager = userManager;
    }

    /**
     * This method is called when the plugin enables this service.
     * Services should perform their initialization logic here.
     *
     * @param plugin the main plugin instance
     */
    @Override
    public void enable(@NonNull JavaPlugin plugin) {
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(this.userManager), plugin);

        Bukkit.getPluginManager().registerEvents(
                new EntityDamageByEntityListener(this.classRegistry, this.userManager),
                plugin
        );

        Bukkit.getPluginManager().registerEvents(
                new EntityDamageListener(
                        this.applyShieldDamageUseCase,
                        this.classRegistry,
                        this.userManager
                ),
                plugin
        );

        Bukkit.getPluginManager().registerEvents(
                new PlayerMoveListener(
                        this.applyMovementAttributesUseCase,
                        this.classRegistry,
                        this.userManager
                ),
                plugin
        );

        Lamp<BukkitCommandActor> lamp = BukkitLamp.builder(plugin).build();
        lamp.register(new ClassCommand(this.showClassesMenuUseCase, this.classRegistry, this.userManager));
    }
}