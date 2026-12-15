package se.chalmers.group21.spa.model.persistence.memory;

import se.chalmers.group21.spa.model.group.Roles;
import se.chalmers.group21.spa.model.group.Group;
import se.chalmers.group21.spa.model.group.GroupRepository;
import se.chalmers.group21.spa.model.user.UserRepository;
import se.chalmers.group21.spa.model.user.User;

import java.util.*;

/**
 * This repository is used to run our program locally or in memory. It creates stores and changes the values on
 * groups only in memory.
 *
 *@author Carl Juréus
 */

public class InMemoryGroupRepo implements GroupRepository{
    public HashSet<Group> groups;

    public InMemoryGroupRepo (UserRepository userRepo){
        this.groups = new HashSet<>();


    }

    @Override
    public void save(Group group) {
        if (findGroupById(group.getGroupCode()) != null){
            throw new IllegalArgumentException("group already exists" + group.getGroupName());
        }
        groups.add(group);
    }


    @Override
    public void addMember(UUID groupId, User user) {
        Group group = findGroupById(groupId);
        group.addMember(user);
    }

    @Override
    public void removeMember(UUID groupId, User UserToRemove) {
        Group group = findGroupById(groupId);
        group.removeMember(UserToRemove);
    }

    @Override
    public Group findGroupById(UUID id) {
        for (Group g : groups) {
            if (g.getGroupCode().equals(id))
                return g;
        }
        return null;
    }

    @Override
    public void changeRole(UUID groupId, User userThatChanges, User userToChange, Roles role) {
        Group group = findGroupById(groupId);
        group.changeRole(userThatChanges, userToChange, role);
    }

    @Override
    public HashMap<Group,String> findGroupsByUser(User user) {
        HashMap<Group, String> GroupAndRole = new HashMap<>();
        for(Group group : groups){
            Roles role = group.getMembers().get(user);
            if (role != null){
                GroupAndRole.put(group, role.toString());
            }

        }
        return GroupAndRole;
    }
}