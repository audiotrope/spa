package se.chalmers.group21.spa.controller.profile;

import se.chalmers.group21.spa.model.user.User;
import se.chalmers.group21.spa.view.profile.UserDetailsView;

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

public class UserDetailsController {
    private User user;
    private UserDetailsView view;

    public UserDetailsController(User user, UserDetailsView view){
        this.view = view;
        this.user = user;

        updateView();

    }

    /**
     * updates the view with the user details
     */
    void updateView(){
        view.setUserDetails(
                user.getUsername(),
                user.getUserId().toString()
        );


    }

}
