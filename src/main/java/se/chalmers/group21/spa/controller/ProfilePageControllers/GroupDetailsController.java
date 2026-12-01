package se.chalmers.group21.spa.controller.ProfilePageControllers;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.Interfaces.GroupRepository;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.view.GroupsView;

import java.util.Map;

/**
 * This controller handels the group details in the profile page. updateView() updates the view with whatever
 * groups the logged in user is a part of and also what role the user has in these groups
 * @author Carl Juréus
 */

public class GroupDetailsController implements Controller {
    private GroupsView view;
    private User user;
    private GroupManager manager;

    public GroupDetailsController(User user,  GroupsView view, GroupManager manager) {

        this.view = view;
        this.user = user;
        this.manager = manager;
        updateView();
    }

    public void updateView(){
        view.clearGroups();
        for (Map.Entry<Group, String> entry :manager.getGroupsForUser(user).entrySet()){
            Group group = entry.getKey();
            String role = entry.getValue();
            view.setGroupDetails(group.getGroupName(),role);
        }

    }

    @Override
    public Node getView() {
        return view;
    }
}
