package se.chalmers.group21.spa.controller;

import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.view.AddMemberDetailView;
import se.chalmers.group21.spa.view.AddMemberDetailViewModel;
// plus imports for AddMemberDetailView and AddMemberDetailModel from your view package

import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

import static java.awt.SystemColor.text;

/**
 * Handles the panel used to add a member to a group. It shows an AddMemberDetailView on top of the application,
 * looks up the user that was typed in through UserManager and adds the user through GroupManager. If the model
 * rejects the input, for example an unknown username or a user that is already a member, the error message is
 * returned to the panel, which stays open and shows it. The controller does not own a single view, so it does not
 * implement Controller.
 *
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * @author Thyra Öfverström
 */
public class AddMemberDetailController {
    private final GroupManager groupManager;
    private final UserManager userManager;
    private final StackPane overlayHost;

    public AddMemberDetailController(GroupManager groupManager, UserManager userManager, StackPane overlayHost) {
        this.groupManager = groupManager;
        this.userManager = userManager;
        this.overlayHost = overlayHost;
    }

    public void open(Group group) {
        AddMemberDetailView view = new AddMemberDetailView(new AddMemberDetailViewModel(group.getGroupName()));
        view.setOnAdd(username -> add(group, username));
        view.showIn(overlayHost);
    }

    private Optional<String> add(Group group, String username) {
        UUID userId;
        try {
            userId = UUID.fromString(username.trim());
        } catch (IllegalArgumentException e) {
            return Optional.of("That is not a valid user ID");
        }
        try {
            User user = userManager.getUser(userId);                  // throws if there is no such user
            groupManager.joinGroup(group.getGroupCode(), user);
            return Optional.empty();
        } catch (IllegalArgumentException | IllegalStateException | SQLException e) {
            return Optional.of(e.getMessage());
        }
    }
}