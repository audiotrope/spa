package se.chalmers.group21.spa.model.User;


import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.entities.TaskAssignment;

import java.util.*;


public class User {
    private String username;
    private final UUID userId;
    private final ArrayList<String> courses;
    private final ArrayList<Group> groups;

    //TODO
    //Todos todos;
    //Schedule schedule;

    public User(UUID id, String username){
        this.userId = id;
        this.username = username;
        this.courses = new ArrayList<>();
        this.groups = new ArrayList<>();

    }

    public User(String username){
        this(UUID.randomUUID(), username);
    }

    public void leaveGroup(Group group){
        groups.remove(group);

    }
    public void joinGroup(Group group){
        group.addMember(this);
    }

    public void createGroup(String groupname){
        Group group = new Group(groupname, this);
        groups.add(group);
    }
    public String getUsername(){
        return username;
    }

    public void changeUsername(String newUsername){
        this.username = newUsername;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof User)) {
            return false;
        }

        User other = (User) obj;
        return Objects.equals(userId, other.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    public void addGroupToUser(Group group){
        groups.add(group);
    }
    public List<Group> getUsersGroups(){
        return List.copyOf(groups);
    }

    public void removeCourse (String course){
        courses.remove(course);
    }
    public void addCourse (String courseName){
        courses.add(courseName);
    }
    public UUID getUserId(){
        return userId;
    }

    //TODO grades
}
