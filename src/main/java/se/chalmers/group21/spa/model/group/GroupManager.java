package se.chalmers.group21.spa.model.group;

import se.chalmers.group21.spa.model.user.User;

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

    /**
     *
     * @param name name of group
     * @param creator who created the group
     * @return a new group
     */
    public Group createGroup(String name, User creator ){
        Group group = new Group(name, creator);
        repo.save(group);

        return group;
    }

    /**
     *
     * @param groupId id of the group we want to find
     * @return the group with the groupId
     */
    public Group getGroup(UUID groupId){
        Group group = repo.findGroupById(groupId);
        if (group == null){
            throw new IllegalArgumentException("ingen grupp med id" + groupId);
        }
        return group;
    }


    /**
     * adds a user to a group
     * @param groupId group we want to join
     * @param user user that want to join
     */
    public void joinGroup(UUID groupId, User user) throws SQLException {
        repo.addMember(groupId, user);
    }


    /**
     * Removes member from a group
     * @param groupId the UUID of the group we want to leave
     * @param user user that wants to leave
     */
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

    /**
     *
     * @param groupId the UUID of the group that we want to change in
     * @param userThatChanges the user that is performing the change
     * @param userToChange  the user that we want to change the role of
     * @param role the role we want to change
     */
    public void updateRole(UUID groupId, User userThatChanges, User userToChange, Roles role) throws SQLException{
        Group group = getGroup(groupId);
        if (!group.changeRole(userThatChanges, userToChange, role)) {
            throw new IllegalStateException("Only an admin can change roles");
        }
        repo.changeRole(groupId, userThatChanges,userToChange, role);
    }


    /**
     *
     * @param user the user we want to get the groups for
     * @return all the groups a user is a part of
     */
    public HashMap<Group, String> getGroupsForUser(User user) {
        return repo.findGroupsByUser(user);
    }


}
