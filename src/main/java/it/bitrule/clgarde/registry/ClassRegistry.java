package it.bitrule.clgarde.registry;

import it.bitrule.clgarde.Main;
import it.bitrule.clgarde.component.ClassAttributes;
import it.bitrule.clgarde.component.MovementClassBuffer;
import it.bitrule.clgarde.component.NumericalClassBuffer;
import lombok.NonNull;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.*;

public final class ClassRegistry {

    private final @NonNull Map<String, ClassAttributes> entries = new HashMap<>();

    public void loadAll(final @NonNull JavaPlugin plugin) {
        final File directory = new File(plugin.getDataFolder(), "classes");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IllegalStateException("Could not create the classes directory");
        }

        final File[] files = directory.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        for (final File file : files) {
            final String fileName = file.getName();
            final String classId = fileName.substring(0, fileName.lastIndexOf('.')).toLowerCase();

            final YamlConfiguration configuration = YamlConfiguration.loadConfiguration(file);

            final String displayName = configuration.getString("display_name");
            if (displayName == null || displayName.isBlank()) {
                throw new IllegalStateException("Could not find the display name in the class file: " + fileName);
            }

            final String materialName = configuration.getString("material");
            if (materialName == null || materialName.isBlank()) {
                throw new IllegalStateException("Could not find the material name in the class file: " + fileName);
            }

            final ConfigurationSection buffsSection = configuration.getConfigurationSection("buffs");
            if (buffsSection == null) {
                throw new IllegalStateException("Could not find the buffs section in the class file: " + fileName);
            }

            final ItemStack icon = Main.deserializeItemStack(configuration.getConfigurationSection("icon"));
            if (icon == null) {
                throw new IllegalStateException("Could not find the icon section in the class file: " + fileName);
            }

            final List<NumericalClassBuffer> criticalChanceBuffers = new ArrayList<>();
            final List<NumericalClassBuffer> resistanceBuffers = new ArrayList<>();
            final List<MovementClassBuffer> movementBuffers = new ArrayList<>();

            for (final String buffId : buffsSection.getKeys(false)) {
                final ConfigurationSection buffSection = buffsSection.getConfigurationSection(buffId);
                if (buffSection == null) {
                    throw new IllegalStateException("Could not find the buff section in the class file: " + fileName);
                }

                final String type = buffSection.getString("type");
                if (type == null || type.isBlank()) {
                    throw new IllegalStateException("Could not find the type in the buff section in the class file: " + fileName);
                }

                if (type.equals("movement")) {
                    movementBuffers.add(MovementClassBuffer.fromConfig(buffSection));
                } else if (type.equals("critical_chance")) {
                    criticalChanceBuffers.add(NumericalClassBuffer.fromConfig(buffSection));
                } else if (type.equals("resistance")) {
                    resistanceBuffers.add(NumericalClassBuffer.fromConfig(buffSection));
                } else {
                    throw new IllegalStateException("Unknown buff type: " + type);
                }
            }

            final Map<String, Double> weaponDamageMultipliers = new HashMap<>();

            final ConfigurationSection weaponMultipliersSection = configuration.getConfigurationSection("weapon_multipliers");
            if (weaponMultipliersSection != null) {
                for (final String weaponType : weaponMultipliersSection.getKeys(false)) {
                    weaponDamageMultipliers.put(weaponType.toLowerCase(), weaponMultipliersSection.getDouble(weaponType, 1.0));
                }
            }

            this.entries.put(
                    classId,
                    new ClassAttributes(
                            criticalChanceBuffers,
                            resistanceBuffers,
                            movementBuffers,
                            weaponDamageMultipliers,

                            configuration.getDouble("normal_speed", 1.0),
                            configuration.getDouble("crouch_speed", 1.0),

                            configuration.getDouble("max_health", 20.0),
                            configuration.getDouble("armor_value", 0.0),
                            configuration.getDouble("attack_cooldown", 1.0),
                            configuration.getDouble("shield_durability", 1.0),
                            configuration.getDouble("fall_damage_reduction", 0.0),

                            configuration.getInt("slot", -1),
                            icon
                    )
            );
        }
    }

    public @Nullable ClassAttributes findById(final @NonNull String id) {
        return this.entries.get(id);
    }

    public @NonNull Set<Map.Entry<String, ClassAttributes>> entries() {
        return this.entries.entrySet();
    }
}