package se.chalmers.group21.spa.model;

import org.junit.jupiter.api.Test;
import se.chalmers.group21.spa.model.kanban.entities.TaskList;
import se.chalmers.group21.spa.model.kanban.enums.Status;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * This class handles the tests of the logic for the class TaskList.
 * @author Thyra Öfverström
 */

public class TaskListTest {
    @Test
    void testCreateTaskList(){
        TaskList taskList = new TaskList("Test", 0, Status.TODO);

        assertNotNull(taskList);
        assertEquals("Test", taskList.getTitle());
    }

    @Test
    void testRenameTaskList(){
        TaskList taskList = new TaskList("Test", 0, Status.TODO);
        taskList.rename("done");

        assertEquals("done", taskList.getTitle());
    }

    @Test
    void testReoderTaskList(){
        TaskList taskList = new TaskList("Test", 0, Status.TODO);
        int newPosition = 2;
        taskList.reorder(newPosition);

        assertEquals(newPosition, taskList.getPosition());
    }
}
