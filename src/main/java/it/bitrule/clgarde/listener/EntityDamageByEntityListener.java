package it.bitrule.clgarde.listener;

import it.bitrule.clgarde.component.ClassAttributes;
import it.bitrule.clgarde.component.NumericalClassBuffer;
import it.bitrule.clgarde.component.User;
import it.bitrule.clgarde.component.WeaponType;
import it.bitrule.clgarde.manager.UserManager;
import it.bitrule.clgarde.registry.ClassRegistry;
import lombok.NonNull;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.OptionalDouble;
import java.util.concurrent.ThreadLocalRandom;

public final class EntityDamageByEntityListener implements Listener {

    private final @NonNull ClassRegistry classRegistry;
    private final @NonNull UserManager userManager;

    public EntityDamageByEntityListener(
            final @NonNull ClassRegistry classRegistry,
            final @NonNull UserManager userManager
    ) {
        this.classRegistry = classRegistry;
        this.userManager = userManager;
    }

    @EventHandler
    public void onEntityDamageByEntityEvent(final @NonNull EntityDamageByEntityEvent ev) {
        if (!(ev.getDamager() instanceof Player player)) return;

        final User user = this.userManager.getIfPresent(player.getUniqueId());
        if (user == null) return;

        final String selectedClassId = user.getSelectedClassId();
        if (selectedClassId == null) return;

        final ClassAttributes classAttributes = this.classRegistry.findById(selectedClassId);
        if (classAttributes == null) return;

        if (user.shouldCancelAttack(classAttributes.attackCooldown())) {
            ev.setCancelled(true);
            return;
        }

        final OptionalDouble criticalChance = classAttributes.criticalChanceBuffers().stream()
                .filter(buffer -> buffer.condition().test(player))
                .mapToDouble(NumericalClassBuffer::value)
                .max();
        if (criticalChance.isEmpty() || ThreadLocalRandom.current().nextDouble() >= criticalChance.getAsDouble()) return;

        ev.setDamage(ev.getDamage() * 1.5);
    }

    @EventHandler (priority = EventPriority.HIGHEST)
    public void onEntityDamageByEntityEvent0(final @NonNull EntityDamageByEntityEvent ev) {
        if (ev.isCancelled()) return;

        Player attacker = null;
        if (ev.getDamager() instanceof Player) {
            attacker = (Player) ev.getDamager();
        } else if (ev.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player) {
                attacker = (Player) projectile.getShooter();
            }
        }

        if (attacker == null) return;

        final User user = this.userManager.getIfPresent(attacker.getUniqueId());
        if (user == null) return;

        final String selectedClassId = user.getSelectedClassId();
        if (selectedClassId == null) return;

        final ClassAttributes classAttributes = this.classRegistry.findById(selectedClassId);
        if (classAttributes == null) return;

        final double multiplier = classAttributes.weaponDamageMultipliers().getOrDefault(
                WeaponType.fromInventory(attacker).getConfigKey(),
                1.0d
        );
        if (multiplier <= 1.0d) return;

        ev.setDamage(ev.getDamage() * multiplier);
    }
}