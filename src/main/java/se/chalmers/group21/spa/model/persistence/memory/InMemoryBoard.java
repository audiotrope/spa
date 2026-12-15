package se.chalmers.group21.spa.model.persistence.memory;

import se.chalmers.group21.spa.model.kanban.repositorys.BoardRepository;
import se.chalmers.group21.spa.model.kanban.entities.Board;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of BoardRepository that stores boards in a map to run the application local.
 * @author Thyra Öfverström
 */

public class InMemoryBoard implements BoardRepository {
    private Map<UUID, Board> boards  = new HashMap<>();

    @Override
    public void save(Board board) {
        boards.put(board.getId(), board);
    }

    @Override
    public Optional<Board> findById(UUID id) {
        return Optional.ofNullable(boards.get(id));
    }

    @Override
    public Optional<Board> findByGroupId(UUID groupId) {
        return boards.values().stream()
                .filter(board -> board.getGroupId().equals(groupId))
                .findFirst();
    }

}
