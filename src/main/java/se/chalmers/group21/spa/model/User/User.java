package se.chalmers.group21.spa.model.User;


import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.entities.TaskAssignment;

import java.util.*;

/**
 * User class
 *
 * This is how we build a user. Each user has a unique ID nr and a username.
 *
 * User provides functions to create, identify, find and update users.
 *
 * @author Carl Juréus
 *
 */

public class User {
    private String username;
    private final UUID userId;



    public User(UUID id, String username){
        this.userId = id;
        this.username = username;

    }

    public User(String username){
        this(UUID.randomUUID(), username);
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

    public UUID getUserId(){
        return userId;
    }

    //TODO grades
}
