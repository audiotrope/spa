package se.chalmers.group21.spa.model.ManagerTodo;

import se.chalmers.group21.spa.model.Interfaces.BoardRepository;
import se.chalmers.group21.spa.model.Interfaces.TaskRepository;
import se.chalmers.group21.spa.model.entities.Board;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.model.enums.Status;

import java.time.LocalDate;
import java.util.*;

/**
 * This class handles the application's task related operations. It creates, updates and deletes both personal and
 * group tasks. It also manages task assignments and unassignments. It retrives tasks based on their list, owner or
 * assigned user. For the user's personal task overview it combines personal tasks and assigned group tasks when
 * retrieving the tasks. To store and retrieve tasks it uses the task repository.
 *
 * Methods genereated by AI: createGroupTask(String title,String description, LocalDate deadline, UUID boardId, UUID listId, Set<UUID> assignedUserIds),
 * getTaskById(UUID taskId), getTasksByListId(UUID listId), DEADLINE_ORDER, getPersonalTasks(UUID userId),
 * getPersonalTasks(UUID userId, Status status)
 * @author Thyra Öfverström

 */

public class TaskManager {
    private final TaskRepository taskRepository;
    private final BoardRepository boardRepository;

    public TaskManager(TaskRepository taskRepository, BoardRepository boardRepository){
        this.taskRepository = taskRepository;
        this.boardRepository = boardRepository;
    }

    public Task createPersonalTask(String title, String description, LocalDate deadline, UUID ownerId) {
        Task task = Task.createPersonal(title, description, deadline, ownerId);
        taskRepository.save(task);
        return task;
    }

    public void updateTask(UUID taskId, String title, String description, Status status, LocalDate deadline) {
        Task task = getTaskById(taskId);
        task.changeTitle(title);
        task.changeDescription(description);
        task.changeStatus(status);
        task.changeDeadline(deadline);
        taskRepository.save(task);
    }

    //AI
    private static final Comparator<Task> DEADLINE_ORDER =
            Comparator.comparing((Task task) -> task.getStatus() == Status.DONE)
                    .thenComparing(Task::getDeadline, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Task::getTitle);
    //AI
    public List<Task> getTasksByListId(UUID listId) {
        return taskRepository.findByListId(listId).stream()
                .sorted(DEADLINE_ORDER)
                .toList();
    }

    //AI
    public Task createGroupTask(String title, String description, LocalDate deadline, UUID boardId, UUID listId, Set<UUID> assignedUserIds) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Board not found"));
        TaskList list = board.findList(listId)
                .orElseThrow(() ->
                        new IllegalArgumentException("TaskList does not belong to this board"));
        Task task = Task.createGroup(title, description, deadline, boardId, listId, assignedUserIds);
        task.changeStatus(list.getStatus());
        taskRepository.save(task);
        return task;
    }

    public void deleteTask(UUID taskId) {
        getTaskById(taskId);
        taskRepository.delete(taskId);
    }

    public void changeDescription(String description, UUID taskId) {
        Task task = getTaskById(taskId);
        task.changeDescription(description);
        taskRepository.save(task);
    }

    public void changeTitle(String title, UUID taskId) {
        Task task = getTaskById(taskId);
        task.changeTitle(title);
        taskRepository.save(task);
    }

    public void changeDeadline(LocalDate deadline, UUID taskId) {
        Task task = getTaskById(taskId);
        task.changeDeadline(deadline);
        taskRepository.save(task);
    }

    public void changeStatus(Status status, UUID taskId) {
        Task task = getTaskById(taskId);
        task.changeStatus(status);
        taskRepository.save(task);
    }

    //AI
    public List<Task> getPersonalTasks(UUID userId) {
        List<Task> tasks = new ArrayList<>();
        tasks.addAll(taskRepository.findPersonal(userId));
        tasks.addAll(taskRepository.findAssignedGroup(userId));
        tasks.sort(DEADLINE_ORDER);
        return tasks;
    }

    //AI
    public List<Task> getPersonalTasks(UUID userId, Status status) {
        return getPersonalTasks(userId).stream()
                .filter(task -> task.getStatus() == status)
                .toList();
    }

    //AI
    public Task getTaskById(UUID taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found"));
    }

    public List<Task> getAssignedTasks(UUID userId) {
        return taskRepository.findAssignedGroup(userId);
    }

    public void assignUser(UUID taskId, UUID userId) {
        Task task = getTaskById(taskId);
        task.assignUser(userId);
        taskRepository.save(task);
    }

    public void unassignUser(UUID taskId, UUID userId) {
        Task task = getTaskById(taskId);
        task.unassignUser(userId);
        taskRepository.save(task);
    }

}

