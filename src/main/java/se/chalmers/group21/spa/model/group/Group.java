package se.chalmers.group21.spa.model.group;

import se.chalmers.group21.spa.model.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Group class
 *
 * This is how we build the groups. Each group has a unique ID nr, a group name and members. Every member also has a
 * role, MEMBER or ADMIN.
 *
 * Group provides functions such as removeMember, getGroupName, addMember, removeMember....
 * retrieving and changing the information regarding the group
 *
 * @author Carl Juréus
 *
 */


public class Group {
    private final UUID groupId;
    private String groupName;
    private HashMap<User, Roles> members;

    public Group(String name, User creator) {
        this.members = new HashMap<>();
        members.put(creator, Roles.ADMIN);
        this.groupId = UUID.randomUUID();
        this.groupName = name;

    }

    public Group(UUID groupId, String name) {
        this.members = new HashMap<>();
        this.groupId = groupId;
        this.groupName = name;
    }

    /**
     *
     * @return the UUID correlated to the group
     */
    public UUID getGroupCode() {
        return groupId;
    }
    /**
     *
     * @return the group name correlated to the group
     */
    public String getGroupName() {
        return groupName;
    }

    /**
     * adds a member to the group
     * @param newMember Is the member that is added
     */

    public void addMember(User newMember) {
        if (!members.containsKey(newMember)) {
            members.put(newMember, Roles.MEMBER);
        }

    }

    /**
     * removes users form the group
     * @param memberToRemove is the member that is removed.
     * if memberToRemove is ADMIN we update the role of another member so that the number of admins stays the same
     *
     */

    public void removeMember(User memberToRemove) {
        if (members.get(memberToRemove) == Roles.ADMIN) {
            for (User user : members.keySet()) {
                if (members.get(user) == Roles.MEMBER) {
                    changeRole(memberToRemove, user, Roles.ADMIN);
                    break;

                }
            }

        }
        members.remove(memberToRemove);
    }

    /**
     *
     * @return a copy of the members HashMap
     */
    public Map<User, Roles> getMembers() {
        return Map.copyOf(members);

    }
    // LoadMember ska endast användas för att lägga in användare från databasen
    public void loadMember(User user, Roles role) {
        members.put(user, role);
    }

    /**
     *
     * @param user thath is checked
     * @return a bool if the user is admin or not in the group.
     */
    boolean isAdmin(User user) {
        return members.get(user) == Roles.ADMIN;
    }

    /**
     *
     * @param currentUser the user that performs the change
     * @param userToChange the user that we want to change the role of.
     * @param role the new role that we want to assign.
     * @return if successful or not
     */
    public boolean changeRole(User currentUser, User userToChange, Roles role) {
        if (!members.containsKey(currentUser) || !members.containsKey(userToChange)) {
            return false;
        }
        if (!isAdmin(currentUser)) {
            return false;
        }

        members.put(userToChange, role);
        return true;
    }


}