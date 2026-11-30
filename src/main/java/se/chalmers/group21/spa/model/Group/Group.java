package se.chalmers.group21.spa.model.Group;

import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.enums.Roles;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Group {
    private final UUID groupId;
    private String groupName;
    private HashMap<User, Roles> getMembers;

    public Group(String name, User creator){
        this.getMembers = new HashMap<>();
        getMembers.put(creator, Roles.ADMIN);

        this.groupId = UUID.randomUUID();
        this.groupName = name;

        creator.addGroupToUser(this);
    }
    public Group(String name){
        this.getMembers = new HashMap<>();
        this.groupId = UUID.randomUUID();
        this.groupName = name;
    }

    public UUID getGroupCode(){
        return groupId;
    }

    public String getGroupName(){
        return groupName;
    }

    public void addMember(User newMember){
        if (!getMembers.containsKey(newMember)) {
            getMembers.put(newMember, Roles.MEMBER);
            newMember.addGroupToUser(this);
        }

    }

    public void removeMember(User memberToRemove){
        if(getMembers.get(memberToRemove) == Roles.ADMIN){
            for(User user : getMembers.keySet()){
                if (getMembers.get(user)==Roles.MEMBER){
                    changeRole(memberToRemove, user, Roles.ADMIN);
                    break;

                }
            }

        }
        getMembers.remove(memberToRemove);
    }

    public Map<User, Roles> getMembers(){
        return Map.copyOf(getMembers);
    }

    boolean isAdmin(User user){
        return getMembers.get(user) == Roles.ADMIN;
    }

    public void changeRole(User currentUser, User userToChange, Roles role) {
        if (getMembers.containsKey(currentUser) && getMembers.containsKey(userToChange)) {
            if (isAdmin(currentUser)) {
                getMembers.remove(userToChange);
                getMembers.put(userToChange, role);
            }
        }
    }
}
