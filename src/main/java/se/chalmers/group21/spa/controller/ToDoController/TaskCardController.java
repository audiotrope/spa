package se.chalmers.group21.spa.controller.ToDoController;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.view.enums.DeadlineState;
import se.chalmers.group21.spa.view.ToDo.*;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 *
 * @author Thyra Öfverström
 */
public class TaskCardController implements Controller {
    private final TaskCardView view;

    public TaskCardController(TaskDetailController taskDetailController, Task task, Runnable onSaved) {
        TaskCardView cardView = new TaskCardView(toViewModel(task));
        cardView.setOnClicked(id -> taskDetailController.openEdit(id, saved -> {
            cardView.update(toViewModel(saved));
            onSaved.run();
        }));
        this.view = cardView;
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

    @Override
    public TaskCardView getView() {
        return view;
    }
}