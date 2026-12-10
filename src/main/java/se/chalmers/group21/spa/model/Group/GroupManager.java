package se.chalmers.group21.spa.model.Group;

import se.chalmers.group21.spa.model.interfaces.GroupRepository;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.enums.Roles;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Group manager.
 *
 * This manager connects the group with the repository of our choice. I have only implemented InMemory and a Supabase
 * repository. But this makes it easier for us to chose what kind of repo we want to use. It doesn't matter if we use
 * inMemory ort a DB the GroupManger will update or retrieve the information from the correct place.
 *
 * @author Carl Juréus
 *
 */

public class GroupManager {
    private final GroupRepository repo;

    public GroupManager(GroupRepository repo) {
        this.repo = repo;
    }

    public Group createGroup(String name, User creator ){
        Group group = new Group(name, creator);
        repo.save(group);

        return group;
    }

    public Group getGroup(UUID groupId){
        Group group = repo.findGroupById(groupId);
        if (group == null){
            throw new IllegalArgumentException("ingen grupp med id" + groupId);
        }
        return group;
    }

    public void joinGroup(UUID groupId, User user) throws SQLException {
        repo.addMember(groupId, user);
    }

    public void leaveGroup(UUID groupId, User user) throws SQLException {
        Group group = getGroup(groupId);
        Map<User, Roles> rolesBefore = group.getMembers();

        group.removeMember(user);
        repo.removeMember(groupId, user);
        for(User member : group.getMembers().keySet()){
            if(!group.getMembers().get(member).equals(rolesBefore.get(member))){     //Kollar om rollen har uppdaterats
                Roles newRole = group.getMembers().get(member);
                for(User newAdmin : group.getMembers().keySet()){
                    if(group.getMembers().get(newAdmin).equals(Roles.ADMIN)){       // om den har det så byter vi roll
                        repo.changeRole(groupId, newAdmin, member, newRole);        // i repot också.
                    }

                }

            }
        }
    }

    public void updateRole(UUID groupId, User userThatChanges, User userToChange, Roles role) throws SQLException{
        Group group = getGroup(groupId);
        if (!group.changeRole(userThatChanges, userToChange, role)) {
            throw new IllegalStateException("Only an admin can change roles");
        }
        repo.changeRole(groupId, userThatChanges,userToChange, role);
    }

    public HashMap<Group, String> getGroupsForUser(User user) {
        return repo.findGroupsByUser(user);
    }


}
