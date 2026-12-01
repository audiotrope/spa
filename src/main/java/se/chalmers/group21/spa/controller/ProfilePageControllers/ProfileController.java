package se.chalmers.group21.spa.controller.ProfilePageControllers;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.view.GroupsView;
import se.chalmers.group21.spa.view.ProfileView;
import se.chalmers.group21.spa.view.UserDetailsView;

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
        GroupsView groupDetails = new GroupsView();
        UserDetailsController details = new UserDetailsController(loggedInUser, userDetailsView);

        userDetailsController = new UserDetailsController(
                loggedInUser,
                profileView.getUserDetailsView()
        );

         settingsController = new SettingsController(
                 loggedInUser,
                 profileView.getSettingsView(),
                 userManager,
                 details::updateView
                                 );

        //profileView.setUserDetailsView(userDetailsView);

        groupDetailsController = new GroupDetailsController(
                loggedInUser,
                profileView.getGroupsView(),
                groupManager
        );

        //System.out.println(userDetailsView.getChildren());

    }

    @Override
    public Node getView() {
        return profileView.getView();
    }

    public ProfileView getProfileView() {
        return profileView;
    }
}
