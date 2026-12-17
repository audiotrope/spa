package se.chalmers.group21.spa.model.kanban.entities;

import se.chalmers.group21.spa.model.kanban.enums.Status;
import se.chalmers.group21.spa.model.kanban.enums.TaskType;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a single task, which is either personal or belongs to a group. It stores the title, description,
 * status, deadline and type. A personal task stores the ID of its owner. A group task stores the IDs of its board
 * and list, and manages its assignments. A task handles changes to its own state and enforces its own rules: the
 * title cannot be empty, and only group tasks can have assigned users. It also decides if the deadline has passed
 * or is close, and a finished task is never overdue. New tasks are created with createPersonal and createGroup,
 * and restore recreates a task that was read from storage with the ID, status and assignments it had.
 *
 * Methods genereated by AI: assignUser(UUID userId),
 * createPersonal(String title, String description, LocalDate deadline, UUID ownerId),
 *createGroup(String title, String description, LocalDate deadline, UUID boardId, UUID listId, Set<UUID> assignedUserIds)
 * restore(UUID id, String title, String description, Status status, LocalDate deadline, TaskType type, UUID ownerId,
 * UUID boardId, UUID listId, Set<UUID> assignedUserIds).
 * @author Thyra Öfverström
 */

public class Task {
    private String title;
    private String description;
    private Status status;
    private final UUID id;
    private LocalDate deadline;
    private Set<TaskAssignment> assignments;
    private final TaskType type;
    private final UUID boardId;
    private UUID listId;
    private final UUID ownerId;

    public Task(String title, String description, LocalDate deadline, TaskType type, UUID ownerId, UUID boardId, UUID listId){
        this(UUID.randomUUID(), title, description, Status.TODO, deadline, type, ownerId, boardId, listId, Set.of());
    }

    private Task(UUID id, String title, String description, Status status, LocalDate deadline, TaskType type,
                 UUID ownerId, UUID boardId, UUID listId, Set<UUID> assignedUserIds) {
        this.id = id;
        this.title = requireValidTitle(title);
        this.description = description;
        this.status = status;
        this.deadline = deadline;
        this.type = type;
        this.ownerId = ownerId;
        this.boardId = boardId;
        this.listId = listId;
        this.assignments = new HashSet<>();
        for (UUID userId : assignedUserIds) {
            this.assignments.add(new TaskAssignment(userId));
        }
    }

    /**
     * Restores a task from the memory
     * @param id
     * @param title
     * @param description
     * @param status
     * @param deadline
     * @param type
     * @param ownerId
     * @param boardId
     * @param listId
     * @param assignedUserIds
     * @return Task
     */
    //AI
    public static Task restore(UUID id, String title, String description, Status status, LocalDate deadline,
                               TaskType type, UUID ownerId, UUID boardId, UUID listId, Set<UUID> assignedUserIds) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(type, "type");
        return new Task(id, title, description, status, deadline, type, ownerId, boardId, listId,
                assignedUserIds == null ? Set.of() : assignedUserIds);
    }

    /**
     * Change the descripion of a task
     * @param description
     */
    public void changeDescription(String description){
        this.description = description;
    }

    /**
     * Change the title of a task
     * @param title
     */
    public void changeTitle(String title){
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title;
    }

    /**
     * Vaidates that it is a valid title for the task
     * @param title
     * @return String
     */
    private static String requireValidTitle(String title){
        if (title == null || title.isBlank()){
            throw new IllegalArgumentException("Title cannot be empty");
        }
        return title;
    }

    /**
     * Changes the status of a task
     * @param status
     */
    public void changeStatus(Status status){
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        if (type == TaskType.GROUP) {
            throw new IllegalStateException("The status of a group task follows its list");
        }
        this.status = status;
    }

    /**
     * Changes the list id and status when moved to a new list by the board
     * @param targetListId
     * @param newStatus
     */
    void moveToList(UUID targetListId, Status newStatus){
        if (type != TaskType.GROUP) {
            throw new IllegalStateException("Only group tasks belongs to a list");
        }
        if (newStatus == null || targetListId == null){
            throw new IllegalStateException("Status or list id can not be null");
        }
        this.listId = targetListId;
        this.status = newStatus;
    }

    /**
     * Changes the deadline of a task
     * @param deadline
     */
    public void changeDeadline(LocalDate deadline){
        this.deadline = deadline;
    }

    /**
     * Returns the title of the task
     * @return String
     */
    public String getTitle(){
        return title;
    }

    /**
     * Returns the status of the task
     * @return Status
     */
    public Status getStatus(){
        return status;
    }

    /**
     * Returns the deadline of the task
     * @return LocalDate
     */
    public LocalDate getDeadline(){
        return deadline;
    }

    /**
     * Returns the id of the task
     * @return UUID
     */
    public UUID getId(){
        return id;
    }

    /**
     * Returns the id of the user that creates the task
     * @return UUID
     */
    public UUID getOwnerId(){return ownerId;}

    /**
     * Returns the id of which list a task belongs to
     * @return UUID
     */
    public UUID getListId(){
        return listId;
    }

    /**
     * Checks if a task is over deadline
     * @return boolean
     */
    public boolean overDeadline(){
        return !isDone() && deadline != null && !deadline.isAfter(LocalDate.now());
    }

    /**
     * Checks if a deadline of a task is within tree days
     * @return boolean
     */
    public boolean isDeadlineSoon(){
        return !isDone() && deadline != null && deadline.isAfter(LocalDate.now())
                && !deadline.isAfter(LocalDate.now().plusDays(3));
    }

    /**
     * Checks if the tasks is done
     * @return boolean
     */
    private boolean isDone(){
        return status == Status.DONE;
    }

    /**
     * Returns who are assigned to the task
     * @return Set<TaskAssignment>
     */
    public Set<TaskAssignment> getAssignments() {
        return Set.copyOf(assignments);
    }

    /**
     * Assigns a user to the task
     * @param userId
     */
    //AI
    public void assignUser(UUID userId){
       if (type != TaskType.GROUP){
            throw new IllegalArgumentException(
                    "Only group tasks can have assignments"
            );
       }
       if (userId == null){
           throw new IllegalArgumentException(
                   "User ID can not be null"
           );
       }
       assignments.add(new TaskAssignment(userId));
    }

    /**
     * Returns the description of the task
     * @return String
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the type of the task, personal or group
     * @return TaskType
     */
    public TaskType getType() {
        return type;
    }

    /**
     * returns the id of the board the task belongs to
     * @return UUID
     */
    public UUID getBoardId() {
        return boardId;
    }

    /**
     * Unassigns a user form a task
     * @param userId
     */
    public void unassignUser(UUID userId){
        assignments.removeIf(user -> user.getUserId().equals(userId));
    }

    /**
     * Creates a personal task
     * @param title
     * @param description
     * @param deadline
     * @param ownerId
     * @return Task
     */
    //AI
    public static Task createPersonal(String title, String description, LocalDate deadline, UUID ownerId) {
        return new Task(title, description, deadline, TaskType.PERSONAL, ownerId, null, null);
    }

    /**
     * Creates a group task
     * @param title
     * @param description
     * @param deadline
     * @param boardId
     * @param listId
     * @param status
     * @param assignedUserIds
     * @return
     */
    //AI
    static Task createGroup(String title, String description, LocalDate deadline, UUID boardId, UUID listId,
                            Status status, Set<UUID> assignedUserIds) {
        return new Task(UUID.randomUUID(), title, description, status, deadline, TaskType.GROUP,
                null, boardId, listId, assignedUserIds == null ? Set.of() : assignedUserIds);
    }
}
