package se.chalmers.group21.spa.model.kanban.entities;

import se.chalmers.group21.spa.model.kanban.enums.Status;

import java.time.LocalDate;
import java.util.*;

/**
 * Represents the board of one group. It owns the task lists of the board and keeps them in order. A new board is
 * created with four default lists (Ongoing, To do, Done and Backlog) through create, and a board that is read from
 * storage is recreated with restore. The board also finds and reorders its lists, and validates and performs the
 * move of a task to another list on the same board, so that the task gets the status of the new list.
 *
 * Methods genereated by AI: reorderTaskList(UUID listId, int newPosition), moveTask(Task task, UUID targetListId),
 * findList(UUID listId), restore(UUID id, UUID groupId, List<TaskList> taskLists),
 * createTask(String title, String description, LocalDate deadline, UUID listId, Set<UUID> assignedUserIds)
 * @author Thyra Öfvertsröm
 */

public class Board {
    private ArrayList<TaskList> taskLists;
    private final UUID id;
    private final UUID groupId;

    private Board(UUID id, UUID groupId, ArrayList<TaskList> taskLists) {
        this.id = id;
        this.groupId = groupId;
        this.taskLists = taskLists;
    }

    //AI
    public static Board create(UUID groupId) {
        Board board = new Board(UUID.randomUUID(), groupId, new ArrayList<>());
        board.addList(new TaskList("Ongoing", 0, Status.DOING));
        board.addList(new TaskList("To do", 1, Status.TODO));
        board.addList(new TaskList("Done", 2, Status.DONE));
        board.addList(new TaskList("Backlog", 3, Status.TODO));
        return board;
    }

    //AI
    public static Board restore(UUID id, UUID groupId, List<TaskList> taskLists) {
        ArrayList<TaskList> sorted = new ArrayList<>(taskLists);
        sorted.sort(Comparator.comparingInt(TaskList::getPosition));
        return new Board(id, groupId, sorted);
    }

    public void addList(TaskList list){
        taskLists.add(list);
    }

    // For future use with dynamic tasklists
    public void removeList(UUID taskListId){
        taskLists.removeIf(
                list -> list.getId().equals(taskListId)
        );
    }

    public UUID getId(){
        return id;
    }

    public UUID getGroupId(){
        return groupId;
    }

    public List<TaskList> getTaskLists(){
        return List.copyOf(taskLists);
    }
    //AI
    public Optional<TaskList> findList(UUID listId) {
        return taskLists.stream()
                .filter(list -> list.getId().equals(listId))
                .findFirst();
    }

    // AI
    public Task createTask(String title, String description, LocalDate deadline, UUID listId,
                           Set<UUID> assignedUserIds) {
        TaskList list = findList(listId).orElseThrow(() ->
                new IllegalArgumentException("TaskList does not belong to this board"));
        return Task.createGroup(title, description, deadline, id, listId, list.getStatus(), assignedUserIds);
    }

    //AI
    public void moveTask(Task task, UUID targetListId) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }

        if (!this.id.equals(task.getBoardId())) {
            throw new IllegalArgumentException(
                    "Task does not belong to this board");
        }

        TaskList target = findList(targetListId).orElseThrow(() ->
                new IllegalArgumentException("Target list does not belong to this board"));

        task.moveToList(targetListId, target.getStatus());
    }

    public boolean containsList(UUID listId) {
        return findList(listId).isPresent();
    }

    //AI
    // For future use
    public void reorderTaskList(UUID listId, int newPosition) {
        if (newPosition < 0 || newPosition >= taskLists.size()) {
            throw new IllegalArgumentException("Invalid position");
        }

        TaskList taskList = taskLists.stream()
                .filter(list -> list.getId().equals(listId))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("TaskList not found"));

        taskLists.remove(taskList);
        taskLists.add(newPosition, taskList);
        for (int i = 0; i < taskLists.size(); i++) {
            taskLists.get(i).reorder(i);
        }
    }
}
