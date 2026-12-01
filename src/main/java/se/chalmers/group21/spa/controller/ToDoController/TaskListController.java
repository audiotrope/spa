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
    private final TaskCardController taskCardController;
    private final TaskDetailController taskDetailController;
    private TaskListView view;
    public TaskListController(TaskManager taskManager, TaskCardController taskCardController,
                              TaskDetailController taskDetailController) {
        this.taskManager = taskManager;
        this.taskCardController = taskCardController;
        this.taskDetailController = taskDetailController;
        this.view = null;
    }

    public TaskListView createView(UUID boardId, TaskList taskList) {
        return createView(boardId, taskList, taskId -> { });
    }

    public TaskListView createView(UUID boardId, TaskList taskList, Consumer<UUID> onTaskDropped) {
        UUID listId = taskList.getId();
        view = new TaskListView(toViewModel(taskList));
        refresh(listId, view);
        view.setOnAddClicked(() ->
                taskDetailController.openCreate(boardId, listId, task -> refresh(listId, view)));
        view.setOnTaskDropped(onTaskDropped);
        return view;
    }

    public void refresh(UUID listId, TaskListView view) {
        view.setCards(taskManager.getTasksByListId(listId).stream()
                .map(task -> taskCardController.createView(task, () -> refresh(listId, view)))
                .toList());
    }

    private TaskListViewModel toViewModel(TaskList taskList) {
        return new TaskListViewModel(taskList.getTitle(), taskList.getPosition());
    }

    @Override
    public Node getView() {
        return view;
    }
}