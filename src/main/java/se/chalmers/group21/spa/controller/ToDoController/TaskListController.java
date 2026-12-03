package se.chalmers.group21.spa.controller.ToDoController;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.view.ToDo.TaskCardView;
import se.chalmers.group21.spa.view.ToDo.TaskListView;
import se.chalmers.group21.spa.view.ToDo.TaskListViewModel;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Connects a TaskList to its view. It fetches the tasks of the list from TaskManager, lets TaskCardController
 * create a card for each of them and puts the cards in a TaskListView. When the add button is pressed it asks
 * TaskDetailController to open the panel for a new task, and adds the created task as a card in the list.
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

    public void setOnAddClicked(Runnable onAddClicked) {
        view.setOnAddClicked(onAddClicked);
        view.setAddButtonVisible(true);
    }

    public void setOnTaskDropped(Consumer<UUID> onTaskDropped) {
        view.setOnTaskDropped(onTaskDropped);
    }

    public void refresh() {
        view.setCards(tasks.get().stream()
                .map(task -> new TaskCardController(taskDetailController, task, this::refresh).getView())
                .toList());
    }

    @Override
    public TaskListView getView() {
        return view;
    }
}