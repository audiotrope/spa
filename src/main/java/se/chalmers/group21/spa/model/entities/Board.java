package se.chalmers.group21.spa.model.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * This class represents a board belonging to a specific group. It contains and managers the task lists beloning to the
 * board. It also handles operations such as addning, removning and reordering task lists. When moving tasks it
 * validates that tasks are moved to a valid list within the board.
 *
 * Methods genereated by AI: reorderTaskList(UUID listId, int newPosition), moveTask(Task task, UUID targetListId),
 * findList(UUID listId)
 * @author Thyra Öfvertsröm
 */

public class Board {
    private ArrayList<TaskList> taskLists;
    private final UUID id;
    private final UUID groupId;

   public Board(UUID groupId) {
            this.groupId = groupId;
            this.id = UUID.randomUUID();
            this.taskLists = new ArrayList<>();
   }

    public void addList(TaskList list){
        taskLists.add(list);
    }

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

        task.changeListId(targetListId);
        task.changeStatus(target.getStatus());
    }

    public boolean containsList(UUID listId) {
        return findList(listId).isPresent();
    }

    //AI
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
