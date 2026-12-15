package se.chalmers.group21.spa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.group21.spa.model.kanban.repositorys.BoardRepository;
import se.chalmers.group21.spa.model.kanban.repositorys.TaskRepository;
import se.chalmers.group21.spa.model.kanban.managerKanban.BoardManager;
import se.chalmers.group21.spa.model.kanban.managerKanban.TaskManager;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryBoard;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryTask;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.model.kanban.enums.Status;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * This file was made by AI.
 * This class handles the tests of the logic to move a task.
 * @author Thyra Öfverström
 */


class BoardManagerMoveTest {
    private TaskManager taskManager;
    private BoardManager boardManager;
    private UUID boardId;
    private UUID todoListId;
    private UUID doneListId;

    @BeforeEach
    void setUp() {
        TaskRepository taskRepository = new InMemoryTask();
        BoardRepository boardRepository = new InMemoryBoard();
        taskManager = new TaskManager(taskRepository, boardRepository);
        boardManager = new BoardManager(taskRepository, boardRepository);
        boardId = boardManager.createBoard(UUID.randomUUID()).getId();
        todoListId = boardManager.getTaskLists(boardId).get(1).getId();   // "To do"
        doneListId = boardManager.getTaskLists(boardId).get(2).getId();   // "Done"
    }

    @Test
    void newTaskGetsTheStatusOfItsList() {
        Task task = taskManager.createGroupTask("task", null, null, boardId, doneListId, null);

        assertEquals(Status.DONE, task.getStatus());
    }

    @Test
    void movingATaskChangesItsListAndStatus() {
        Task task = taskManager.createGroupTask("task", null, null, boardId, todoListId, null);

        boardManager.moveTask(boardId, task.getId(), doneListId);

        assertEquals(doneListId, task.getListId());
        assertEquals(Status.DONE, task.getStatus());
    }

    @Test
    void movingToAListOnAnotherBoardIsRejected() {
        Task task = taskManager.createGroupTask("task", null, null, boardId, todoListId, null);

        assertThrows(IllegalArgumentException.class,
                () -> boardManager.moveTask(boardId, task.getId(), UUID.randomUUID()));
    }
}