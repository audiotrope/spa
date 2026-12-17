package se.chalmers.group21.spa.controller.kanban;

import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.kanban.manager.BoardManager;
import se.chalmers.group21.spa.model.kanban.manager.TaskManager;
import se.chalmers.group21.spa.model.kanban.entities.TaskList;
import se.chalmers.group21.spa.view.kanban.BoardView;
import se.chalmers.group21.spa.view.kanban.records.TaskListViewModel;

import java.util.*;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Controller for the board of a group. It builds the board view and creates one TaskListController for each list
 * on the board. When a task is dropped on a list it asks BoardManager to move the task, and then refreshes all
 * lists, since both the old and the new list change.
 * @author Thyra Öfverström
 */

public class BoardController implements Controller {
    private final BoardManager boardManager;
    private final UUID boardId;
    private final BoardView view = new BoardView();
    private final List<TaskListController> listControllers = new ArrayList<>();

    public BoardController(BoardManager boardManager, TaskManager taskManager,
                           TaskDetailController taskDetailController, UUID boardId) {
        this.boardManager = boardManager;
        this.boardId = boardId;
        for (TaskList taskList : boardManager.getTaskLists(boardId)) {
            UUID listId = taskList.getId();
            TaskListController listController = new TaskListController(taskDetailController,
                    new TaskListViewModel(taskList.getTitle(), taskList.getPosition()),
                    () -> taskManager.getTasksByListId(listId));
            listController.setOnAddClicked(() ->
                    taskDetailController.openCreate(boardId, listId, task -> listController.refresh()));
            listController.setOnTaskDropped(taskId -> moveTask(taskId, listId));
            listControllers.add(listController);
        }
        view.setLists(listControllers.stream().map(TaskListController::getView).toList());
    }

    /**
     * Moves a task from one list to another list in the same board. Needs the task is and the target
     * list id as UUIDs.
     */
    private void moveTask(UUID taskId, UUID targetListId) {
        boardManager.moveTask(boardId, taskId, targetListId);
        listControllers.forEach(TaskListController::refresh);
    }

    /**
     * Returns the board view
     */
    @Override
    public BoardView getView() {
        return view;
    }
}