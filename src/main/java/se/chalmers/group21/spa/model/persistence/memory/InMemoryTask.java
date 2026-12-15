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

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(UUID id) { //AI
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public void delete(UUID id) {
        tasks.remove(id);
    }

    @Override
    public List<Task> findByListId(UUID listId) {
        return tasks.values().stream()
                .filter(task -> listId.equals(task.getListId()))
                .toList();
    }

    // AI
    @Override
    public List<Task> findPersonal(UUID userId) {
        return tasks.values().stream()
                .filter(task -> task.getType() == TaskType.PERSONAL)
                .filter(task -> userId.equals(task.getOwnerId()))
                .toList();
    }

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
