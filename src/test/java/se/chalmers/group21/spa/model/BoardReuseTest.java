package se.chalmers.group21.spa.model;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import se.chalmers.group21.spa.model.kanban.managerKanban.BoardManager;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryBoard;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryTask;

import static org.junit.jupiter.api.Assertions.*;

class BoardReuseTest {
    @Test
    void returningUserKeepsExistingBoard() {
        var boards = new InMemoryBoard();
        var groupId = UUID.randomUUID();
        var first = new BoardManager(new InMemoryTask(), boards).getOrCreateBoard(groupId);
        var next = new BoardManager(new InMemoryTask(), boards);
        assertEquals(first.getId(), next.getOrCreateBoard(groupId).getId());
        assertThrows(IllegalArgumentException.class, () -> next.createBoard(groupId));
    }
}
