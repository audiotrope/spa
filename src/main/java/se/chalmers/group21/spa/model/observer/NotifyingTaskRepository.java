package se.chalmers.group21.spa.model.observer;

import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.interfaces.TaskRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class NotifyingTaskRepository implements TaskRepository {
    private final TaskRepository delegate;
    private final ModelSubject subject;

    public NotifyingTaskRepository(TaskRepository delegate, ModelSubject subject) {
        this.delegate = delegate;
        this.subject = subject;
    }

    @Override
    public void save(Task task) {
        delegate.save(task);
        subject.notifyObservers();
    }

    @Override
    public void delete(UUID id) {
        delegate.delete(id);
        subject.notifyObservers();
    }

    @Override
    public Optional<Task> findById(UUID id) {
        return delegate.findById(id);
    }

    @Override
    public List<Task> findByListId(UUID listId) {
        return delegate.findByListId(listId);
    }

    @Override
    public List<Task> findPersonal(UUID userId) {
        return delegate.findPersonal(userId);
    }

    @Override
    public List<Task> findAssignedGroup(UUID userId) {
        return delegate.findAssignedGroup(userId);
    }
}