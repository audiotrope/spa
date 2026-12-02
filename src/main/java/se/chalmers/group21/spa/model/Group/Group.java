package se.chalmers.group21.spa.model.Group;

import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.enums.Roles;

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

    public UUID getGroupCode() {
        return groupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void addMember(User newMember) {
        if (!members.containsKey(newMember)) {
            members.put(newMember, Roles.MEMBER);
        }

    }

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

    public Map<User, Roles> getMembers() {
        return Map.copyOf(members);

    }
// LoadMember ska endast användas för att lägga in användare från databasen
    public void loadMember(User user, Roles role) {
        members.put(user, role);
    }

    boolean isAdmin(User user) {
        return members.get(user) == Roles.ADMIN;
    }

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