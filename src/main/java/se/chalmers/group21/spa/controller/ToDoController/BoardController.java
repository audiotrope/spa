package se.chalmers.group21.spa.controller.ToDoController;

import se.chalmers.group21.spa.model.ManagerTodo.BoardManager;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.view.ToDo.BoardView;
import se.chalmers.group21.spa.view.ToDo.TaskListView;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 *
 * @author Thyra Öfverström
 */

public class BoardController {
    private final BoardManager boardManager;
    private final TaskListController taskListController;

    public BoardController(BoardManager boardManager, TaskListController taskListController) {
        this.boardManager = boardManager;
        this.taskListController = taskListController;
    }

    public BoardView createView(UUID boardId) {
        Map<UUID, TaskListView> listViews = new LinkedHashMap<>();
        for (TaskList taskList : boardManager.getTaskLists(boardId)) {
            UUID listId = taskList.getId();
            listViews.put(listId, taskListController.createView(boardId, taskList,
                    taskId -> moveTask(boardId, taskId, listId, listViews)));
        }

        BoardView view = new BoardView();
        view.setLists(List.copyOf(listViews.values()));
        return view;
    }

    private void moveTask(UUID boardId, UUID taskId, UUID targetListId, Map<UUID, TaskListView> listViews) {
        boardManager.moveTask(boardId, taskId, targetListId);
        listViews.forEach(taskListController::refresh);
    }
}