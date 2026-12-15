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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * This file was made by AI.
 * This class handles the tests of the logic that the tasks gets sorted by their deadlines.
 * @author Thyra Öfverström
 */

class TaskManagerSortingTest {
    private TaskManager taskManager;
    private UUID boardId;
    private UUID listId;

    @BeforeEach
    void setUp() {
        TaskRepository taskRepository = new InMemoryTask();
        BoardRepository boardRepository = new InMemoryBoard();
        taskManager = new TaskManager(taskRepository, boardRepository);
        BoardManager boardManager = new BoardManager(taskRepository, boardRepository);
        boardId = boardManager.createBoard(UUID.randomUUID()).getId();
        listId = boardManager.getTaskLists(boardId).get(1).getId();
    }

    private Task create(String title, LocalDate deadline) {
        return taskManager.createGroupTask(title, null, deadline, boardId, listId, null);
    }

    @Test
    void overdueFirstAndTasksWithoutDeadlineLast() {
        create("later", LocalDate.now().plusDays(10));
        create("none", null);
        create("overdue", LocalDate.now().minusDays(2));
        create("soon", LocalDate.now().plusDays(1));

        List<String> titles = taskManager.getTasksByListId(listId).stream().map(Task::getTitle).toList();

        assertEquals(List.of("overdue", "soon", "later", "none"), titles);
    }

}
