package se.chalmers.group21.spa.model.observer;

/**
 * Observer that is notified when stored data has changed. It is a functional interface, so a method reference
 * can be used as an observer.
 * @author Thyra Öfverström
 */
@FunctionalInterface
public interface ModelObserver {
    void modelChanged();
}