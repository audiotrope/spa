package se.chalmers.group21.spa.model.observer;

import se.chalmers.group21.spa.model.entities.Board;
import se.chalmers.group21.spa.model.interfaces.BoardRepository;

import java.util.Optional;
import java.util.UUID;

public class NotifyingBoardRepository implements BoardRepository {
    private final BoardRepository delegate;
    private final ModelSubject subject;

    public NotifyingBoardRepository(BoardRepository delegate, ModelSubject subject) {
        this.delegate = delegate;
        this.subject = subject;
    }

    @Override
    public void save(Board board) {
        delegate.save(board);
        subject.notifyObservers();
    }

    @Override
    public Optional<Board> findById(UUID id) {
        return delegate.findById(id);
    }

    @Override
    public Optional<Board> findByGroupId(UUID groupId) {
        return delegate.findByGroupId(groupId);
    }
}
