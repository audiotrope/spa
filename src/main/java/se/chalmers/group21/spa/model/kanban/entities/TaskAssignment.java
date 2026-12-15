package se.chalmers.group21.spa.model.kanban.entities;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents the assignment of a group task to one user, by storing the unique ID of the user. Several users can
 * be assigned to the same task. Two assignments are equal if they have the same user ID, which prevents the same
 * user from being assigned twice to a task.
 *
 * Methods genereated by AI: equals(Object obj)
 * @author Thyra Öfverström
 */
public class TaskAssignment {
    private final UUID userId;

    public TaskAssignment(UUID userId){
        this.userId = userId;
    }

    public UUID getUserId(){
        return userId;
    }

    //AI
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TaskAssignment)) {
            return false;
        }

        TaskAssignment other = (TaskAssignment) obj;
        return Objects.equals(userId, other.userId);
    }

    @Override
    public int hashCode() { //AI
        return Objects.hash(userId);
    }
}

