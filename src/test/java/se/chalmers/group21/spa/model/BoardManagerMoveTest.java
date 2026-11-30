package se.chalmers.group21.spa.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.group21.spa.model.Interfaces.BoardRepository;
import se.chalmers.group21.spa.model.Interfaces.TaskRepository;
import se.chalmers.group21.spa.model.ManagerTodo.BoardManager;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.Memory.InMemoryBoard;
import se.chalmers.group21.spa.model.Memory.InMemoryTask;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.enums.Status;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
        todoListId = boardManager.createTaskList(boardId, "To do", Status.TODO).getId();
        doneListId = boardManager.createTaskList(boardId, "Done", Status.DONE).getId();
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