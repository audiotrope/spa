package se.chalmers.group21.spa.model.persistence.memory;

import se.chalmers.group21.spa.model.kanban.repositorys.TaskRepository;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.model.kanban.enums.TaskType;

import java.util.*;

/**
 * Implementation of TaskRepository that stores tasks in a map to run the application local.
 * Methods created by AI: findPersonal(UUID userId), findAssignedGroup(UUID userId)
 * @author Thyra Öfverström
 */
public class InMemoryTask implements TaskRepository {
    private Map<UUID, Task> tasks  = new HashMap<>();

    /**
     * Saves the task to a map
     * @param task
     */
    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task);
    }

    /**
     * Finds the right task in the map with that id and return it
     * @param id
     * @return Optional<Task>
     */
    @Override
    public Optional<Task> findById(UUID id) { //AI
        return Optional.ofNullable(tasks.get(id));
    }

    /**
     * Removes a task from the map
     * @param id
     */
    @Override
    public void delete(UUID id) {
        tasks.remove(id);
    }

    /**
     * Find all the tasks that belongs to a list
     * @param listId
     * @return List<Task>
     */
    @Override
    public List<Task> findByListId(UUID listId) {
        return tasks.values().stream()
                .filter(task -> listId.equals(task.getListId()))
                .toList();
    }

    /**
     * Find the personal tasks in the map for the user
     * @param userId
     * @return List<Task>
     */
    // AI
    @Override
    public List<Task> findPersonal(UUID userId) {
        return tasks.values().stream()
                .filter(task -> task.getType() == TaskType.PERSONAL)
                .filter(task -> userId.equals(task.getOwnerId()))
                .toList();
    }

    /**
     * Find which group tasks a user is assigned to
     * @param userId
     * @return List<Task>
     */
    // AI
    @Override
    public List<Task> findAssignedGroup(UUID userId) {
        return tasks.values().stream()
                .filter(task -> task.getType() == TaskType.GROUP)
                .filter(task -> task.getAssignments().stream()
                        .anyMatch(assignment ->
                                userId.equals(assignment.getUserId())))
                .toList();
    }
}
