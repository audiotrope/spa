package se.chalmers.group21.spa.model.Group;

import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.enums.Roles;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Group {
    private final UUID groupId;
    private String groupName;
    private HashMap<User, Roles> members;

    public Group(String name, User creator) {
        this.members = new HashMap<>();
        members.put(creator, Roles.ADMIN);
        this.groupId = UUID.randomUUID();
        this.groupName = name;

        creator.addGroupToUser(this);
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
            newMember.addGroupToUser(this);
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

    public void loadMember(User user, Roles role) {                                         //Ska endast användas för
        members.put(user, role);                                                            // att lägga in användare från databasen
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