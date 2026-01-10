package it.bitrule.clgarde.listener;

import it.bitrule.clgarde.component.ClassAttributes;
import it.bitrule.clgarde.component.NumericalClassBuffer;
import it.bitrule.clgarde.component.User;
import it.bitrule.clgarde.manager.UserManager;
import it.bitrule.clgarde.registry.ClassRegistry;
import it.bitrule.clgarde.usecase.ApplyShieldDamageUseCase;
import lombok.NonNull;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public final class EntityDamageListener implements Listener {

    private final @NonNull ApplyShieldDamageUseCase applyShieldDamageUseCase;
    private final @NonNull ClassRegistry classRegistry;
    private final @NonNull UserManager userManager;

    public EntityDamageListener(
            final @NonNull ApplyShieldDamageUseCase applyShieldDamageUseCase,
            final @NonNull ClassRegistry classRegistry,
            final @NonNull UserManager userManager
    ) {
        this.applyShieldDamageUseCase = applyShieldDamageUseCase;
        this.classRegistry = classRegistry;
        this.userManager = userManager;
    }

    @EventHandler
    public void onEntityDamageEvent(final @NonNull EntityDamageEvent ev) {
        if (!(ev.getEntity() instanceof org.bukkit.entity.Player player)) return;

        final User user = this.userManager.getIfPresent(player.getUniqueId());
        if (user == null) return;

        final String selectedClassId = user.getSelectedClassId();
        if (selectedClassId == null) return;

        final ClassAttributes classAttributes = this.classRegistry.findById(selectedClassId);
        if (classAttributes == null) return;

        // If the resistance is present, we apply the resistance
        // this will decrease the damage done to the attacker
        classAttributes.resistanceBuffers().stream()
                .filter(buffer -> buffer.condition().test(player))
                .mapToDouble(NumericalClassBuffer::value)
                .max()
                .ifPresent(value -> ev.setDamage(ev.getDamage() * (1.0d - value)));

        final double fallDamageReduction = classAttributes.fallDamageReduction();
        if (ev.getCause().equals(EntityDamageEvent.DamageCause.FALL) && fallDamageReduction > 0.0d) {
            ev.setDamage(ev.getDamage() * (1.0d - fallDamageReduction));
        }

        if (player.isBlocking()) {
            this.applyShieldDamageUseCase.execute(player, classAttributes.shieldDurability());
        }

        final double armorValue = classAttributes.armorValue();
        if (armorValue <= 0.0d) return;

        final double finalDamage = ev.getFinalDamage();

        final double diff = finalDamage - Math.max(0, finalDamage - armorValue);
        if (diff <= 0.0d) return;

        ev.setDamage(ev.getDamage() - diff);
    }
}