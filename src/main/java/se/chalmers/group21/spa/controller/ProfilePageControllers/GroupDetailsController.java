package se.chalmers.group21.spa.controller.ProfilePageControllers;

import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.Interfaces.GroupRepository;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.view.GroupsView;

import java.util.Map;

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

    public void updateView(){
        view.clearGroups();
        for (Map.Entry<Group, String> entry :manager.getGroupsForUser(user).entrySet()){
            Group group = entry.getKey();
            String role = entry.getValue();
            view.setGroupDetails(group.getGroupName(),role);
        }
        /*
        for (Group group: user.groups){
            view.setGroupDetails(group.groupName, group.members.get(user).toString());
        }
         */
    }
}
