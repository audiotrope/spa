package se.chalmers.group21.spa.controller.ToDoController;

import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.view.ToDo.TaskCardView;
import se.chalmers.group21.spa.view.ToDo.TaskListView;
import se.chalmers.group21.spa.view.ToDo.TaskListViewModel;

import java.util.List;
import java.util.UUID;

/**
 * Connects a TaskList to its view. It fetches the tasks of the list from TaskManager, lets TaskCardController
 * create a card for each of them and puts the cards in a TaskListView. When the add button is pressed it asks
 * TaskDetailController to open the panel for a new task, and adds the created task as a card in the list.
 * @author Thyra Öfverström
 */
public class TaskListController {
    private final TaskManager taskManager;
    private final TaskCardController taskCardController;
    private final TaskDetailController taskDetailController;

    public TaskListController(TaskManager taskManager, TaskCardController taskCardController,
                              TaskDetailController taskDetailController) {
        this.taskManager = taskManager;
        this.taskCardController = taskCardController;
        this.taskDetailController = taskDetailController;
    }

    public TaskListView createView(UUID boardId, TaskList taskList) {
        UUID listId = taskList.getId();
        TaskListView view = new TaskListView(toViewModel(taskList));
        refresh(view, listId);
        view.setOnAddClicked(() ->
                taskDetailController.openCreate(boardId, listId, task -> refresh(view, listId)));
        return view;
    }

    private void refresh(TaskListView view, UUID listId) {
        view.setCards(taskManager.getTasksByListId(listId).stream()
                .map(task -> taskCardController.createView(task, () -> refresh(view, listId)))
                .toList());
    }

    private TaskListViewModel toViewModel(TaskList taskList) {
        return new TaskListViewModel(taskList.getTitle(), taskList.getPosition());
    }
}