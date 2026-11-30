package se.chalmers.group21.spa.model.entities;

import se.chalmers.group21.spa.model.enums.Status;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a customizable list on a board with a title this can be for example "To do", "Backlog" ect. It stores its
 * title unique ID and position on the board. It also handles renaming and reordering itself.
 * @author Thyra Öfverström
 */

public class TaskList {
    private String title;
    private final UUID id;
    private Integer position;
    private final Status status;

    public TaskList(String title, Integer position, Status status){
        this(UUID.randomUUID(), title, position, status);
    }

    private TaskList(UUID id, String title, Integer position, Status status){
        this.id = id;
        this.title = title;
        this.position = position;
        this.status = status;
    }

    //AI
    public static TaskList restore(UUID id, String title, int position, Status status) {
        return new TaskList(Objects.requireNonNull(id, "id"), title, position, status);
    }
    public Status getStatus(){
        return status;
    }

    public void rename(String title){
        this.title = title;
    }

    public void reorder(Integer position){
        this.position = position;
    }

    public UUID getId(){
        return id;
    }

    public int getPosition(){
        return position;
    }

    public String getTitle(){
        return title;
    }
}
