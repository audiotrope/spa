package se.chalmers.group21.spa.controller.ProfilePageControllers;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.view.GroupsView;
import se.chalmers.group21.spa.view.ProfileView;
import se.chalmers.group21.spa.view.UserDetailsView;


/**
 * This controller handels the connection between the different subcontrollers that the profile is built upon.
 * That is UserDetailsController, GroupDetailsController and SettingsController.
 * It connects the view to the different controllers and gives access to the profile page view
 *
 * It also connects the userManager and groupManager to the relevant controllers
 * @author Carl Juréus
 */



public class ProfileController implements Controller {

    private final ProfileView profileView;
    private final UserDetailsController userDetailsController;
    private final GroupDetailsController groupDetailsController;
    private final GroupManager groupManager;
    private final UserManager userManager;
    private final SettingsController settingsController;

    public ProfileController(User loggedInUser,GroupManager groupManager, UserManager userManager) {
        profileView = new ProfileView();
        this.groupManager = groupManager;
        this.userManager = userManager;

        UserDetailsView userDetailsView = profileView.getUserDetailsView();
        //UserDetailsController details = new UserDetailsController(loggedInUser, userDetailsView);

        userDetailsController = new UserDetailsController(
                loggedInUser,
                profileView.getUserDetailsView()
        );

         settingsController = new SettingsController(
                 loggedInUser,
                 profileView.getSettingsView(),
                 userManager,
                 userDetailsController::updateView
         );

        groupDetailsController = new GroupDetailsController(
                loggedInUser,
                profileView.getGroupsView(),
                groupManager
        );
    }

    public ProfileView getProfileView() {
        return profileView;
    }

    @Override
    public Node getView() {
        return profileView.getView();
    }
}
