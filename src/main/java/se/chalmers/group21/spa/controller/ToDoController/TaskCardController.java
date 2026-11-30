package se.chalmers.group21.spa.controller.ToDoController;

import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.entities.TaskAssignment;
import se.chalmers.group21.spa.model.enums.DeadlineState;
import se.chalmers.group21.spa.model.enums.TaskType;
import se.chalmers.group21.spa.view.ToDo.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 *
 * @author Thyra Öfverström
 */
public class TaskCardController {
    private final TaskDetailController taskDetailController;

    public TaskCardController(TaskDetailController taskDetailController) {
        this.taskDetailController = taskDetailController;
    }

    public TaskCardView createView(Task task, Runnable onSaved) {
        TaskCardView view = new TaskCardView(toViewModel(task));
        view.setOnClicked(id -> taskDetailController.openEdit(id, saved -> {
            view.update(toViewModel(saved));
            onSaved.run();
        }));
        return view;
    }

    public TaskCardView createView(Task task) {
        return createView(task, () -> { });
    }

    private TaskCardViewModel toViewModel(Task task) {
        return new TaskCardViewModel(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDeadline(),
                deadlineStateOf(task),
                task.getAssignments().size()
        );
    }

    private DeadlineState deadlineStateOf(Task task) {
        if (task.getDeadline() == null) {
            return DeadlineState.NONE;
        }
        if (task.overDeadline()) {
            return DeadlineState.OVERDUE;
        }
        if (task.isDeadlineSoon()) {
            return DeadlineState.SOON;
        }
        return DeadlineState.NORMAL;
    }
}