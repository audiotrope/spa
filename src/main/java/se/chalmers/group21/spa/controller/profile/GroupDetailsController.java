package se.chalmers.group21.spa.controller.profile;

import se.chalmers.group21.spa.model.group.Group;
import se.chalmers.group21.spa.model.group.GroupManager;
import se.chalmers.group21.spa.model.user.User;
import se.chalmers.group21.spa.view.profile.GroupsView;

import java.util.Map;

/**
 * This controller handels the group details in the profile page. updateView() updates the view with whatever
 * groups the logged-in user is a part of and also what role the user has in these groups
 * @author Carl Juréus
 */

public class GroupDetailsController {
    private GroupsView view;
    private User user;
    private GroupManager manager;

    public GroupDetailsController(User user,  GroupsView view, GroupManager manager){
        this.view = view;
        this.user = user;
        this.manager = manager;
        updateView();
    }

    /**
     *  Updates the view with all the groups, first clears the existing groups in case there has been a change.
     */

    public void updateView(){
        view.clearGroups();
        for (Map.Entry<Group, String> entry :manager.getGroupsForUser(user).entrySet()){
            Group group = entry.getKey();
            String role = entry.getValue();
            view.setGroupDetails(group.getGroupName(),role);
        }

    }
}
