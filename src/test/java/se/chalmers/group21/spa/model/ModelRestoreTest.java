package se.chalmers.group21.spa.model;

import org.junit.jupiter.api.Test;
import se.chalmers.group21.spa.model.kanban.entities.Board;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.model.kanban.entities.TaskList;
import se.chalmers.group21.spa.model.kanban.enums.Status;
import se.chalmers.group21.spa.model.kanban.enums.TaskType;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * This file was made by AI.
 * This class handles the tests of the logic to restore objects from the database
 * without them getting new IDs ect.
 * @author Thyra Öfverström
 */

class ModelRestoreTest {

    @Test
    void newBoardHasTheFourDefaultLists() {
        Board board = Board.create(UUID.randomUUID());

        List<String> titles = board.getTaskLists().stream().map(TaskList::getTitle).toList();
        assertEquals(List.of("Ongoing", "To do", "Done", "Backlog"), titles);
        assertEquals(Status.DOING, board.getTaskLists().get(0).getStatus());
        assertEquals(Status.DONE, board.getTaskLists().get(2).getStatus());
    }

    @Test
    void restoredBoardKeepsItsIdsAndSortsListsByPosition() {
        UUID boardId = UUID.randomUUID();
        UUID groupId = UUID.randomUUID();
        TaskList second = TaskList.restore(UUID.randomUUID(), "B", 1, Status.TODO);
        TaskList first = TaskList.restore(UUID.randomUUID(), "A", 0, Status.DOING);

        Board board = Board.restore(boardId, groupId, List.of(second, first));

        assertEquals(boardId, board.getId());
        assertEquals(groupId, board.getGroupId());
        assertEquals(List.of(first.getId(), second.getId()),
                board.getTaskLists().stream().map(TaskList::getId).toList());
    }

    @Test
    void restoredTaskKeepsItsIdStatusAndAssignments() {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Task task = Task.restore(id, "Title", "Description", Status.DONE, LocalDate.of(2026, 12, 1),
                TaskType.GROUP, null, UUID.randomUUID(), UUID.randomUUID(), Set.of(userId));

        assertEquals(id, task.getId());
        assertEquals(Status.DONE, task.getStatus());
        assertEquals(1, task.getAssignments().size());
        assertEquals(userId, task.getAssignments().iterator().next().getUserId());
    }
}
