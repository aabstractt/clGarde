package it.bitrule.clgarde.guice;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.google.inject.multibindings.ProvidesIntoSet;
import it.bitrule.clgarde.guice.service.BukkitListenersRegistrationService;
import it.bitrule.clgarde.guice.service.RegistrationService;
import it.bitrule.clgarde.manager.UserManager;
import it.bitrule.clgarde.registry.ClassRegistry;
import it.bitrule.clgarde.usecase.ApplyMovementAttributesUseCase;
import it.bitrule.clgarde.usecase.ApplyShieldDamageUseCase;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.plugin.java.JavaPlugin;
import org.slf4j.Logger;

@RequiredArgsConstructor
public final class MainModule extends AbstractModule {

    private final @NonNull JavaPlugin plugin;

    @Override
    protected void configure() {
        /*if (!this.plugin.getConfig().isConfigurationSection("mongodb")) {
            throw new IllegalStateException("Could not find the mongodb as a configuration section");
        }

        final ConfigurationSection dbSection = this.plugin.getConfig().getConfigurationSection("mongodb");
        if (dbSection == null) {
            throw new IllegalStateException("Could not find the mongodb configuration section");
        }

        final String dbUri = dbSection.getString("uri");
        if (dbUri == null || dbUri.isBlank()) {
            throw new IllegalStateException("Could not find the uri as a string in the mongodb configuration section");
        }

        final String dbName = dbSection.getString("dbname");
        if (dbName == null || dbName.isBlank()) {
            throw new IllegalStateException("Could not find the dbname as a string in the mongodb configuration section");
        }

        MongoClient mongoClient = MongoClients.create(dbUri);*/

        this.bind(Logger.class).toInstance(this.plugin.getComponentLogger());
        this.bind(ApplyMovementAttributesUseCase.class).asEagerSingleton();
        this.bind(ApplyShieldDamageUseCase.class).asEagerSingleton();
        this.bind(ClassRegistry.class).asEagerSingleton();
        this.bind(UserManager.class).asEagerSingleton();
    }

    @ProvidesIntoSet @Singleton
    public @NonNull RegistrationService provideBukkitListenersRegistrationService(
            final @NonNull BukkitListenersRegistrationService bukkitListenersRegistrationService
    ) {
        return bukkitListenersRegistrationService;
    }
}