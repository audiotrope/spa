package se.chalmers.group21.spa.controller.ToDoController;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.entities.TaskAssignment;
import se.chalmers.group21.spa.model.enums.TaskType;
import se.chalmers.group21.spa.view.ToDo.AssigneeOption;
import se.chalmers.group21.spa.view.ToDo.TaskDetailResult;
import se.chalmers.group21.spa.view.ToDo.TaskDetailView;
import se.chalmers.group21.spa.view.ToDo.TaskDetailViewModel;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Handles the panel used to edit an existing task or create a new one. It shows a TaskDetailView on top of the
 * application, passes the input to TaskManager when the user saves, and reports the result back to the caller
 * through a callback. If the model rejects the input, the error message is returned to the panel.
 * @author Thyra Öfverström
 */
public class TaskDetailController{
    private final TaskManager taskManager;
    private final StackPane overlayHost;
    private final Group group;

    public TaskDetailController(TaskManager taskManager, StackPane overlayHost, Group group) {
        this.taskManager = taskManager;
        this.overlayHost = overlayHost;
        this.group = group;
    }

    public void openEdit(UUID taskId, Consumer<Task> onSaved) {
        Task task = taskManager.getTaskById(taskId);
        List<AssigneeOption> options = task.getType() == TaskType.GROUP
                ? assigneeOptions(assignedIds(task))
                : List.of();
        TaskDetailViewModel viewModel =
                new TaskDetailViewModel(task.getTitle(), task.getDescription(), task.getDeadline());

        TaskDetailView detail = new TaskDetailView("Edit task", viewModel, options);
        detail.setOnSave(result -> saveEdit(taskId, result, onSaved));
        detail.showIn(overlayHost);
    }

    public void openCreate(UUID boardId, UUID listId, Consumer<Task> onCreated) {
        TaskDetailViewModel viewModel = new TaskDetailViewModel("", "", null);

        TaskDetailView detail = new TaskDetailView("New task", viewModel, assigneeOptions(Set.of()));
        detail.setOnSave(result -> saveCreate(boardId, listId, result, onCreated));
        detail.showIn(overlayHost);
    }

    private Optional<String> saveEdit(UUID taskId, TaskDetailResult result, Consumer<Task> onSaved) {
        try {
            Task task = taskManager.getTaskById(taskId);
            taskManager.updateTask(taskId, result.title(), result.description(), task.getStatus(), result.deadline());
            updateAssignments(taskId, result.assigneeIds());
            onSaved.accept(taskManager.getTaskById(taskId));
            return Optional.empty();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Optional.of(e.getMessage());
        }
    }

    private Optional<String> saveCreate(UUID boardId, UUID listId, TaskDetailResult result, Consumer<Task> onCreated) {
        try {
            Task task = taskManager.createGroupTask(result.title(), result.description(), result.deadline(),
                    boardId, listId, result.assigneeIds());
            onCreated.accept(task);
            return Optional.empty();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Optional.of(e.getMessage());
        }
    }

    private void updateAssignments(UUID taskId, Set<UUID> selected) {
        Set<UUID> current = assignedIds(taskManager.getTaskById(taskId));
        for (UUID userId : selected) {
            if (!current.contains(userId)) {
                taskManager.assignUser(taskId, userId);
            }
        }
        for (UUID userId : current) {
            if (!selected.contains(userId)) {
                taskManager.unassignUser(taskId, userId);
            }
        }
    }

    private Set<UUID> assignedIds(Task task) {
        return task.getAssignments().stream()
                .map(TaskAssignment::getUserId)
                .collect(Collectors.toSet());
    }

    private List<AssigneeOption> assigneeOptions(Set<UUID> assigned) {
        return group.getMembers().keySet().stream()
                .map(user -> new AssigneeOption(user.getUserId(), user.getUsername(), assigned.contains(user.getUserId())))
                .sorted(Comparator.comparing(AssigneeOption::name))
                .toList();
    }
}
