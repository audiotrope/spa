package se.chalmers.group21.spa.model.observer;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The subject of the Observer pattern. It keeps a list of observers and notifies them when the data has changed.
 * A copy-on-write list is used so that an observer can unregister while the observers are being notified.
 * @author Thyra Öfverström
 */
public class ModelSubject {
    private final List<ModelObserver> observers = new CopyOnWriteArrayList<>();

    public void addObserver(ModelObserver observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    public void removeObserver(ModelObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers() {
        for (ModelObserver observer : observers) {
            observer.modelChanged();
        }
    }
}