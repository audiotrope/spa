package se.chalmers.group21.spa.controller.kanban;

import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.group.Group;
import se.chalmers.group21.spa.model.kanban.manager.TaskManager;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.model.kanban.entities.TaskAssignment;
import se.chalmers.group21.spa.model.kanban.enums.TaskType;
import se.chalmers.group21.spa.view.kanban.records.AssigneeOption;
import se.chalmers.group21.spa.view.kanban.records.TaskDetailResult;
import se.chalmers.group21.spa.view.kanban.TaskDetailView;
import se.chalmers.group21.spa.view.kanban.records.TaskDetailViewModel;

import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Handles the panel used to create a new task or edit an existing one. It shows a TaskDetailView on top of the
 * application and passes the input to TaskManager when the user saves. The result is reported to the caller
 * through a callback. If the model rejects the input, the error message is returned to the panel, which stays
 * open and shows it. The controller does not own a single view, so it does not implement Controller. It finds the
 * group of a task through GroupLookup, so it works for tasks from any group.
 * @author Thyra Öfverström
 */
public class TaskDetailController{
    private final TaskManager taskManager;
    private final StackPane overlayHost;
    private final GroupLookup groupLookup;

    public TaskDetailController(TaskManager taskManager, StackPane overlayHost, GroupLookup groupLookup) {
        this.taskManager = taskManager;
        this.overlayHost = overlayHost;
        this.groupLookup = groupLookup;
    }

    /**
     * Opens the edit panel
     * @param taskId
     * @param onSaved
     * @param onDeleted
     */
    public void openEdit(UUID taskId, Consumer<Task> onSaved, Runnable onDeleted) {
        Task task = taskManager.getTaskById(taskId);
        if (task.getType() == TaskType.GROUP) {
            loadAssignees(task.getBoardId(), assignedIds(task),
                    options -> showEdit(task, options, onSaved, onDeleted));
        } else {
            showEdit(task, List.of(), onSaved, onDeleted);
        }
    }

    /**
     * States what should be shown in the edit panel
     * @param task
     * @param options
     * @param onSaved
     * @param onDeleted
     */
    private void showEdit(Task task, List<AssigneeOption> options, Consumer<Task> onSaved, Runnable onDeleted) {
        UUID taskId = task.getId();
        TaskDetailViewModel viewModel =
                new TaskDetailViewModel(task.getTitle(), task.getDescription(), task.getDeadline());

        TaskDetailView detail = new TaskDetailView("Edit task", viewModel, options);
        detail.setOnSave(result -> saveEdit(taskId, result, onSaved));
        detail.setOnDelete(() -> delete(taskId, onDeleted));
        detail.showIn(overlayHost);
    }

    /**
     * Deletes a task
     * @param taskId
     * @param onDeleted
     * @return Optional<String>
     */
    private Optional<String> delete(UUID taskId, Runnable onDeleted) {
        try {
            taskManager.deleteTask(taskId);
            onDeleted.run();
            return Optional.empty();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Optional.of(e.getMessage());
        }
    }

    /**
     * Opens the create panel to create a task
     * @param boardId
     * @param listId
     * @param onCreated
     */
    public void openCreate(UUID boardId, UUID listId, Consumer<Task> onCreated) {
        loadAssignees(boardId, Set.of(), options -> {
            TaskDetailViewModel viewModel = new TaskDetailViewModel("", "", null);
            TaskDetailView detail = new TaskDetailView("New task", viewModel, options);
            detail.setOnSave(result -> saveCreate(boardId, listId, result, onCreated));
            detail.showIn(overlayHost);
        });
    }

    /**
     * @author Travis Mohlin
     */
    private void loadAssignees(UUID boardId, Set<UUID> assigned, Consumer<List<AssigneeOption>> onLoaded) {
        var request = new javafx.concurrent.Task<List<AssigneeOption>>() {
            @Override
            protected List<AssigneeOption> call() {
                return assigneeOptions(groupLookup.forBoard(boardId), assigned);
            }
        };

        overlayHost.setDisable(true);
        request.setOnSucceeded(event -> {
            overlayHost.setDisable(false);
            onLoaded.accept(request.getValue());
        });
        request.setOnFailed(event -> {
            overlayHost.setDisable(false);
            new Alert(Alert.AlertType.ERROR, "Could not load group members.").show();
        });
        Thread.startVirtualThread(request);
    }

    /**
     * Saves the edit on the task
     * @param taskId
     * @param result
     * @param onSaved
     * @return Optional<String>
     */
    private Optional<String> saveEdit(UUID taskId, TaskDetailResult result, Consumer<Task> onSaved) {
        try {
            taskManager.updateTask(taskId, result.title(), result.description(), result.deadline());
            updateAssignments(taskId, result.assigneeIds());
            onSaved.accept(taskManager.getTaskById(taskId));
            return Optional.empty();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Optional.of(e.getMessage());
        }
    }

    /**
     * Saves the new created task
     * @param boardId
     * @param listId
     * @param result
     * @param onCreated
     * @return
     */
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

    /**
     * Updates the assignments to a task
     * @param taskId
     * @param selected
     */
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

    /**
     * The ids that are assigned to a task
     * @param task
     * @return Set<UUID>
     */
    private Set<UUID> assignedIds(Task task) {
        return task.getAssignments().stream()
                .map(TaskAssignment::getUserId)
                .collect(Collectors.toSet());
    }

    /**
     * A list of the options of assignments that can be done to a task
     * @param group
     * @param assigned
     * @return List<AssigneeOption>
     */
    private List<AssigneeOption> assigneeOptions(Group group, Set<UUID> assigned) {
        return group.getMembers().keySet().stream()
                .map(user -> new AssigneeOption(user.getUserId(), user.getUsername(), assigned.contains(user.getUserId())))
                .sorted(Comparator.comparing(AssigneeOption::name))
                .toList();
    }
}
