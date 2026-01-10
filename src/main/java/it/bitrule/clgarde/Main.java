package it.bitrule.clgarde;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import it.bitrule.clgarde.guice.MainModule;
import it.bitrule.clgarde.guice.service.RegistrationService;
import it.bitrule.clgarde.registry.ClassRegistry;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class Main extends JavaPlugin {

    private @Nullable Injector injector = null;

    private boolean successfullyLoaded = false;

    public void onEnable() {
        //this.saveResource("messages.yml", false);
        //i18n.adjustInternal(YamlConfiguration.loadConfiguration(new File(this.getDataFolder(), "messages.yml")));

        this.injector = Guice.createInjector(new MainModule(this));

        final Set<RegistrationService> registrationServices = this.injector.getInstance(Key.get(new TypeLiteral<>() {}));
        if (registrationServices == null) {
            throw new IllegalStateException("Cannot retrieve Guice services from the injector");
        }

        final ClassRegistry classRegistry = this.injector.getInstance(ClassRegistry.class);
        if (classRegistry == null) {
            throw new IllegalStateException("Cannot retrieve the class registry from the injector");
        }

        this.getComponentLogger().info("[Injector] Loading all classes");
        classRegistry.loadAll(this);


        this.getComponentLogger().info("[Injector] Enabling {} services", registrationServices.size());

        int failureCount = 0;
        for (final RegistrationService registrationService : registrationServices) {
            try {
                registrationService.enable(this);
            } catch (final Exception ex) {
                this.getComponentLogger().error(
                        "[Injection] Failed to enable service {}: {}",
                        registrationService.getClass().getName(),
                        ex.getMessage(),
                        ex
                );
                failureCount++;
            }
        }

        this.getComponentLogger().info(
                "[Injection] Successfully enabled {} services. Failed to enable {} services",
                registrationServices.size() - failureCount,
                failureCount
        );

        this.successfullyLoaded = true;
    }

    @Override
    public void onDisable() {
        if (!this.successfullyLoaded) {
            this.getComponentLogger().warn("cGarde was disabled without being successfully loaded");
            return;
        }

        try {
            this.disable();
        } catch (final Exception ex) {
            this.getComponentLogger().error("An error occurred while trying to disable the plugin", ex);
        }
    }

    private void disable() {
        if (this.injector == null) {
            throw new IllegalStateException("Trying to disable the plugin while the injector is null");
        }

        /*final DrainScheduledRemovalUseCase drainScheduledRemovalUseCase = this.injector.getInstance(DrainScheduledRemovalUseCase.class);
        if (drainScheduledRemovalUseCase == null) {
            throw new IllegalStateException("Could not retrieve the drain scheduled removal use case from the injector");
        }

        drainScheduledRemovalUseCase.execute(true);*/
    }

    public static @Nullable ItemStack deserializeItemStack(final @Nullable ConfigurationSection section) {
        if (section == null) return null;

        final Material material = Optional.ofNullable(section.getString("material"))
                .map(Material::getMaterial)
                .orElse(null);
        if (material == null) {
            throw new IllegalStateException("You must specify a 'material' in the configuration for the item-stack");
        }

        final String displayName = section.getString("display_name");
        if (displayName == null) {
            throw new IllegalStateException("You must specify a 'display_name' in the configuration for the item-stack");
        }

        final ItemStack itemStack = new ItemStack(material);
        final ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.displayName(MiniMessage.miniMessage().deserialize(displayName).decoration(TextDecoration.ITALIC, false));
        itemMeta.lore(section.getStringList("lore").stream()
                .map(str -> MiniMessage.miniMessage().deserialize(str).decoration(TextDecoration.ITALIC, false))
                .collect(Collectors.toList())
        );
        itemMeta.addItemFlags(section.getStringList("flags").stream()
                .map(ItemFlag::valueOf)
                .toArray(ItemFlag[]::new)
        );

        itemStack.setItemMeta(itemMeta);

        return itemStack;
    }
}