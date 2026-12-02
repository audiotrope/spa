package se.chalmers.group21.spa.controller.ToDoController;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.view.ToDo.TaskCardView;
import se.chalmers.group21.spa.view.ToDo.TaskListView;
import se.chalmers.group21.spa.view.ToDo.TaskListViewModel;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Connects a TaskList to its view. It fetches the tasks of the list from TaskManager, lets TaskCardController
 * create a card for each of them and puts the cards in a TaskListView. When the add button is pressed it asks
 * TaskDetailController to open the panel for a new task, and adds the created task as a card in the list.
 * @author Thyra Öfverström
 */
public class TaskListController implements Controller {
    private final TaskManager taskManager;
    private final TaskDetailController taskDetailController;
    private final UUID listId;
    private final TaskListView view;

    public TaskListController(TaskManager taskManager, TaskDetailController taskDetailController,
                              UUID boardId, TaskList taskList, Consumer<UUID> onTaskDropped) {
        this.taskManager = taskManager;
        this.taskDetailController = taskDetailController;
        this.listId = taskList.getId();
        this.view = new TaskListView(new TaskListViewModel(taskList.getTitle(), taskList.getPosition()));

        view.setOnAddClicked(() -> taskDetailController.openCreate(boardId, listId, task -> refresh()));
        view.setOnTaskDropped(onTaskDropped);
        refresh();
    }

    public void refresh() {
        view.setCards(taskManager.getTasksByListId(listId).stream()
                .map(task -> new TaskCardController(taskDetailController, task, this::refresh).getView())
                .toList());
    }

    private TaskListViewModel toViewModel(TaskList taskList) {
        return new TaskListViewModel(taskList.getTitle(), taskList.getPosition());
    }

    @Override
    public TaskListView getView() {
        return view;
    }
}