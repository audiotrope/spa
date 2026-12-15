package se.chalmers.group21.spa.controller.profile;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.controller.schedule.ScheduleController;
import se.chalmers.group21.spa.model.group.GroupManager;
import se.chalmers.group21.spa.model.user.User;
import se.chalmers.group21.spa.model.user.UserManager;
import se.chalmers.group21.spa.view.profile.ProfileView;
import se.chalmers.group21.spa.view.profile.UserDetailsView;

/**
 * This controller handels the connection between the different subcontrollers
 * that the profile is built upon.
 * That is UserDetailsController, GroupDetailsController and SettingsController.
 * It connects the view to the different controllers and gives access to the
 * profile page view
 *
 * It also connects the userManager and groupManager to the relevant controllers
 * 
 * @author Carl Juréus
 */

public class ProfileController implements Controller {

    private final ProfileView profileView;
    private final UserDetailsController userDetailsController;
    private final GroupDetailsController groupDetailsController;
    private final GroupManager groupManager;
    private final UserManager userManager;

    public ProfileController(User loggedInUser, GroupManager groupManager, UserManager userManager,
            ScheduleController scheduleController, Runnable onBackClick) {
        profileView = new ProfileView();
        this.groupManager = groupManager;
        this.userManager = userManager;

        UserDetailsView userDetailsView = profileView.getUserDetailsView();

        profileView.getBackButton().setOnAction(e -> onBackClick.run());

        userDetailsController = new UserDetailsController(
                loggedInUser,
                profileView.getUserDetailsView());

        SettingsController settingsController = new SettingsController(
                loggedInUser,
                profileView.getSettingsView(),
                userManager,
                userDetailsController::updateView);

        groupDetailsController = new GroupDetailsController(
                loggedInUser,
                profileView.getGroupsView(),
                groupManager);

        profileView.setScheduleView(scheduleController.createUserScheduleSection(
                loggedInUser, groupManager.getGroupsForUser(loggedInUser).keySet()));
        ;
    }

    @Override
    public Node getView() {
        return profileView.getView();
    }

    public ProfileView getProfileView() {
        return profileView;
    }
}
