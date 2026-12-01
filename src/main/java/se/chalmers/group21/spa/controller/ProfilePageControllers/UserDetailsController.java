package se.chalmers.group21.spa.controller.ProfilePageControllers;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.view.UserDetailsView;

/**
 *
 * Controller for the user details in the profile page.
 * UserDetailsController connects the information about the logged-in user and the displayed information in the
 * profile-page.
 * So far we only display the username and the users ID-nr so that they can get invited to groups.
 *
 * @author Carl Juréus
 *
 */

public class UserDetailsController implements Controller {
    private User user;
    private UserDetailsView view;

    public UserDetailsController(User user, UserDetailsView view){
        this.view = view;
        this.user = user;

        updateView();

    }

    void updateView(){
        view.setUserDetails(
                user.getUsername(),
                user.getUserId().toString()
        );


    }

    @Override
    public Node getView() {
        return view;
    }
}
