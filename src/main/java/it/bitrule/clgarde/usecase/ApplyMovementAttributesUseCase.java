package it.bitrule.clgarde.usecase;

import it.bitrule.clgarde.component.ClassAttributes;
import lombok.NonNull;
import org.bukkit.entity.Player;

public final class ApplyMovementAttributesUseCase {

    public void execute(final @NonNull Player player, final @NonNull ClassAttributes classAttributes) {
        final boolean isCrouching = player.isSneaking();

        final double vanillaMovementSpeedMultiplier = isCrouching ? 0.1 : 0.2;

        double speedMultiplier = classAttributes.movementBuffer().stream()
                .mapToDouble(buffer -> buffer.value(player))
                .filter(speed -> speed > 0.0d)
                .max()
                .orElse(1.0);
        speedMultiplier *= isCrouching ? classAttributes.crouchSpeed() : classAttributes.normalSpeed();

        final double newSpeed = Math.max(0.0, Math.min(1.0, vanillaMovementSpeedMultiplier * speedMultiplier));

        player.setWalkSpeed((float) newSpeed);
    }
}