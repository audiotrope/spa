package se.chalmers.group21.spa.controller.kanban;

import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.view.enums.DeadlineState;
import se.chalmers.group21.spa.view.kanban.*;
import se.chalmers.group21.spa.view.kanban.records.TaskCardViewModel;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Controller for a single task card. It builds the card from a task, and asks TaskDetailController to open the edit
 * panel when the card is clicked. After the task has been saved it updates the card and tells the list, so that
 * the list can sort its cards again.
 * @author Thyra Öfverström
 */
public class TaskCardController implements Controller {
    private final TaskCardView view;

    public TaskCardController(TaskDetailController taskDetailController, Task task, Runnable onSaved) {
        TaskCardView cardView = new TaskCardView(toViewModel(task));
        cardView.setOnClicked(id -> taskDetailController.openEdit(id,
                saved -> {
                    cardView.update(toViewModel(saved));
                    onSaved.run();
                },
                onSaved));
        this.view = cardView;
    }

    /**
     * Returns a TaskCardViewModel with read-only data that is used in the views
     * @param task
     * @return TaskCardViewModel
     */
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

    /**
     * Returns the deadline state a task has depending on its deadline
     * @param task
     * @return DeadlineState
     */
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

    /**
     * Returns the TaskCardView view
     * @return TaskCardView
     */
    @Override
    public TaskCardView getView() {
        return view;
    }
}
