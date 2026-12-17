package se.chalmers.group21.spa.controller.profile;

import se.chalmers.group21.spa.model.user.User;
import se.chalmers.group21.spa.model.user.UserManager;
import se.chalmers.group21.spa.view.profile.SettingsView;

/**
 * Controller for the settings view.
 *
 * The SettingsController controls the view based on the information from the model.
 * The user is able to change its username. The controller connects the input from the text-field with the view
 * and also whatever repo is used. If the username is updated in the profile page its also updated in the database
 * or in memory, depending on what you use.
 * AI created the Runnable onUsernameChanged and also the lambda-function that "listens" to the save button.
 *
 * @author Carl Juréus
 */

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

    /**
     * Updates the username and updates the view
     */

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
