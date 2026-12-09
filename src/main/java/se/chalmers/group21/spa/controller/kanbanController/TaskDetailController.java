package se.chalmers.group21.spa.controller.kanbanController;

import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.managerKanban.TaskManager;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.entities.TaskAssignment;
import se.chalmers.group21.spa.model.enums.TaskType;
import se.chalmers.group21.spa.view.kanban.AssigneeOption;
import se.chalmers.group21.spa.view.kanban.TaskDetailResult;
import se.chalmers.group21.spa.view.kanban.TaskDetailView;
import se.chalmers.group21.spa.view.kanban.TaskDetailViewModel;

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

    public void openEdit(UUID taskId, Consumer<Task> onSaved, Runnable onDeleted) {
        Task task = taskManager.getTaskById(taskId);
        List<AssigneeOption> options = task.getType() == TaskType.GROUP
                ? assigneeOptions(groupLookup.forBoard(task.getBoardId()), assignedIds(task))
                : List.of();
        TaskDetailViewModel viewModel =
                new TaskDetailViewModel(task.getTitle(), task.getDescription(), task.getDeadline());

        TaskDetailView detail = new TaskDetailView("Edit task", viewModel, options);
        detail.setOnSave(result -> saveEdit(taskId, result, onSaved));
        detail.setOnDelete(() -> delete(taskId, onDeleted));
        detail.showIn(overlayHost);
    }

    private Optional<String> delete(UUID taskId, Runnable onDeleted) {
        try {
            taskManager.deleteTask(taskId);
            onDeleted.run();
            return Optional.empty();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return Optional.of(e.getMessage());
        }
    }

    public void openCreate(UUID boardId, UUID listId, Consumer<Task> onCreated) {
        TaskDetailViewModel viewModel = new TaskDetailViewModel("", "", null);
        TaskDetailView detail = new TaskDetailView("New task", viewModel,
                assigneeOptions(groupLookup.forBoard(boardId), Set.of()));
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

    private List<AssigneeOption> assigneeOptions(Group group, Set<UUID> assigned) {
        return group.getMembers().keySet().stream()
                .map(user -> new AssigneeOption(user.getUserId(), user.getUsername(), assigned.contains(user.getUserId())))
                .sorted(Comparator.comparing(AssigneeOption::name))
                .toList();
    }
}
