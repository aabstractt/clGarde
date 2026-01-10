package it.bitrule.clgarde.usecase;

import lombok.NonNull;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

public final class ApplyShieldDamageUseCase {

    public void execute(final @NonNull Player player, final double shieldDurability) {
        ItemStack itemInOffHand = player.getInventory().getItemInOffHand();
        if (!itemInOffHand.getType().equals(Material.SHIELD)) return;

        if (shieldDurability <= 1.0d || !(itemInOffHand.getItemMeta() instanceof Damageable damageable)) return;

        int currentDamage = damageable.getDamage();
        int maxDurability = itemInOffHand.getType().getMaxDurability();

        if (currentDamage >= maxDurability) return;

        // Reduce durability loss
        int newDamage = (int) (currentDamage + (1.0 - shieldDurability));
        if (newDamage >= maxDurability) return;

        damageable.setDamage(newDamage);
        itemInOffHand.setItemMeta(damageable);
    }
}