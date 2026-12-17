package se.chalmers.group21.spa.controller.kanban;

import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.view.kanban.TaskListView;
import se.chalmers.group21.spa.view.kanban.records.TaskListViewModel;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Controller for one column of tasks. It does not know where its tasks come from. It receives a supplier that
 * fetches them, so the same controller serves both the lists of a board and the status columns of a user's
 * personal overview. For every task it creates a TaskCardController and puts the cards in the view. The add button
 * and drag and drop are only enabled when a handler has been set for them.
 * @author Thyra Öfverström
 */
public class TaskListController implements Controller {
    private final TaskDetailController taskDetailController;
    private final Supplier<List<Task>> tasks;
    private final TaskListView view;

    public TaskListController(TaskDetailController taskDetailController, TaskListViewModel viewModel,
                              Supplier<List<Task>> tasks) {
        this.taskDetailController = taskDetailController;
        this.tasks = tasks;
        this.view = new TaskListView(viewModel);
        view.setAddButtonVisible(false);
        refresh();
    }

    /**
     * This method sets the add button visible and gives it something to do. This is called when a list is created
     * that should have an add button
     * @param onAddClicked
     */
    public void setOnAddClicked(Runnable onAddClicked) {
        view.setOnAddClicked(onAddClicked);
        view.setAddButtonVisible(true);
    }

    /**
     * This enables the drag-and-drop functionality and passes it to the view
     * @param onTaskDropped
     */
    public void setOnTaskDropped(Consumer<UUID> onTaskDropped) {
        view.setOnTaskDropped(onTaskDropped);
    }

    /**
     * refresh the view after a change
     */
    public void refresh() {
        view.setCards(tasks.get().stream()
                .map(task -> new TaskCardController(taskDetailController, task, this::refresh).getView())
                .toList());
    }

    /**
     * returns the TaskListView
     * @return TaskListView
     */
    @Override
    public TaskListView getView() {
        return view;
    }
}