package se.chalmers.group21.spa.controller.ProfilePageControllers;

import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.view.SettingsView;

public class SettingsController {

    private final User user;
    private final SettingsView view;

    public SettingsController(User user, SettingsView view) {
        this.user = user;
        this.view = view;

        view.setUsername(user.getUsername());

        view.getSaveButton().setOnAction(event -> updateUsername());
    }

    private void updateUsername() {
        String newUsername = view.getUsernameInput();

        if (newUsername == null || newUsername.isBlank()) {
            view.setFeedback("Username cannot be empty!");
            return;
        }

        // Dummy-metod tills vidare TODO
        System.out.println("New username: " + newUsername);

        view.setFeedback("Username updated! \nThis will take 2-10 bank days to change");
    }
}
