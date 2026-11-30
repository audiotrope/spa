package se.chalmers.group21.spa.controller.ProfilePageControllers;

import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.view.SettingsView;

public class SettingsController {

    private final User user;
    private final SettingsView view;
    private final UserManager manager;
    private final Runnable onUsernameChanged;

    public SettingsController(User user, SettingsView view, UserManager manager, Runnable onUsernameChanged) {
        this.user = user;
        this.view = view;
        this.manager = manager;
        this.onUsernameChanged = onUsernameChanged;

        view.setUsername(user.getUsername());

        view.getSaveButton().setOnAction(event -> updateUsername());
    }

    private void updateUsername() {
        try {
            User updated = manager.changeUsername(user.getUserId(), view.getUsernameInput());
            user.changeUsername(updated.getUsername());
            view.setFeedback("Username updated!");
            onUsernameChanged.run();
        } catch (IllegalArgumentException e) {
            view.setFeedback(e.getMessage());
        } catch (RuntimeException e) {
            view.setFeedback("Could not update username. Try again.");
        }
    }
}
