package se.chalmers.group21.spa.model;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.group21.spa.model.entities.Board;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.model.enums.Status;
import se.chalmers.group21.spa.model.managerKanban.BoardManager;
import se.chalmers.group21.spa.model.managerKanban.TaskManager;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/**
 * This class handles the tests of the logic for the class Board.
 * @author Thyra Öfverström
 */

public class BoardTest {
    private Board board;


    @BeforeEach
    void setUp() {
        board = Board.create(UUID.randomUUID());
    }

    @Test
    void testCreateBoard(){
        UUID groupId = UUID.randomUUID();
        Board boardtest = Board.create(groupId);

        assertEquals(groupId, boardtest.getGroupId());
    }

    @Test
    void testMoveTask(){

        TaskList taskListOne = new TaskList("Test tasklist", 0, Status.TODO);
        TaskList taskListSecond = new TaskList("Test another tasklist", 1, Status.TODO);
        board.addList(taskListOne);
        board.addList(taskListSecond);
        Task task = board.createTask("Test", "testing", LocalDate.parse("2026-11-30"),taskListOne.getId(), Set.of());
        board.moveTask(task, taskListSecond.getId());

        assertEquals(task.getListId(), taskListSecond.getId());
    }

    @Test
    void testMoveTaskInvalidList(){
        UUID groupId = UUID.randomUUID();
        UUID invalidListId = UUID.randomUUID();
        Board board = Board.create(groupId);
        TaskList taskListOne = new TaskList("Test tasklist", 0, Status.TODO);
        board.addList(taskListOne);
        Task task = board.createTask("Test", "testing", LocalDate.parse("2026-11-30"),taskListOne.getId(), Set.of());

        assertThrows(IllegalArgumentException.class,
                () -> board.moveTask(task, invalidListId));
        assertEquals(taskListOne.getId(), task.getListId());
    }

    @Test
    void testMoveTaskAnotherBoard(){
        UUID groupIdOne = UUID.randomUUID();
        UUID groupIdTwo = UUID.randomUUID();
        Board boardGroupOne = Board.create(groupIdOne);
        Board boardGroupTwo = Board.create(groupIdTwo);
        TaskList taskListOne = new TaskList("Test tasklist", 0, Status.TODO);
        TaskList taskListTwo = new TaskList("Test tasklist for group 2", 0, Status.TODO);
        boardGroupOne.addList(taskListOne);
        boardGroupTwo.addList(taskListTwo);
        Task taskOne = boardGroupOne.createTask("Test", "testing", LocalDate.parse("2026-11-30"),taskListOne.getId(), Set.of());

        assertThrows(IllegalArgumentException.class,
                () -> boardGroupOne.moveTask(taskOne, taskListTwo.getId()));
        assertEquals(taskListOne.getId(), taskOne.getListId());
    }

}
