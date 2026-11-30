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
        TaskListView view = new TaskListView(toViewModel(taskList));
        view.setCards(createCards(taskList.getId()));
        view.setOnAddClicked(() ->
                taskDetailController.openCreate(boardId, taskList.getId(),
                        task -> view.addCard(taskCardController.createView(task))));
        return view;
    }

    private List<TaskCardView> createCards(UUID listId) {
        return taskManager.getTasksByListId(listId).stream()
                .map(taskCardController::createView)
                .toList();
    }

    private TaskListViewModel toViewModel(TaskList taskList) {
        return new TaskListViewModel(taskList.getTitle(), taskList.getPosition());
    }
}