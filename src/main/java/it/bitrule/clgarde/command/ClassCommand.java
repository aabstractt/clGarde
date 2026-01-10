package it.bitrule.clgarde.command;

import it.bitrule.clgarde.component.User;
import it.bitrule.clgarde.manager.UserManager;
import it.bitrule.clgarde.registry.ClassRegistry;
import it.bitrule.clgarde.usecase.ShowClassesMenuUseCase;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;

@RequiredArgsConstructor
public final class ClassCommand {

    private final @NonNull ShowClassesMenuUseCase showClassesMenuUseCase;
    private final @NonNull ClassRegistry classRegistry;
    private final @NonNull UserManager userManager;

    @Command("class")
    public void execute(final @NonNull Player sender) {
        this.showClassesMenuUseCase.execute(sender);
    }

    @Command("class")
    public void execute(final @NonNull Player sender, final @NonNull String classId) {
        final User user = this.userManager.getIfPresent(sender.getUniqueId());
        if (user == null) {
            throw new IllegalStateException("Could not find the user");
        }

        if (classId.isBlank()) {
            throw new IllegalStateException("Could not find the class id");
        }

        if (this.classRegistry.findById(classId) == null) {
            throw new IllegalStateException("Could not find the class with id: " + classId);
        }

        user.setSelectedClassId(classId);
    }
}