package se.chalmers.group21.spa.controller.ToDoController;

import javafx.scene.Node;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.ManagerTodo.BoardManager;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.view.ToDo.BoardView;
import se.chalmers.group21.spa.view.ToDo.TaskListView;

import java.util.*;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 *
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
            listControllers.add(new TaskListController(taskManager, taskDetailController, boardId, taskList,
                    taskId -> moveTask(taskId, listId)));
        }
        view.setLists(listControllers.stream().map(TaskListController::getView).toList());
    }

    private void moveTask(UUID taskId, UUID targetListId) {
        boardManager.moveTask(boardId, taskId, targetListId);
        listControllers.forEach(TaskListController::refresh);
    }

    @Override
    public BoardView getView() {
        return view;
    }
}