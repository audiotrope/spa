package se.chalmers.group21.spa.model.schedule.entites;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.Schedule;
import se.chalmers.group21.spa.model.schedule.providers.IcsImporter;
/**
 * UserSchedule is the schedule of one user and is connected to the User
 * class via a UUID. It holds the user's own events and always keeps them
 * sorted by start time. It is essentially a wrapper for an ArrayList of events.
 *
 * @author Fredrik Nilsson
 */
public class UserSchedule implements Schedule {




    private final UUID id;
    private final UUID userId;
    private final ArrayList<Event> schedule;
    private final IcsImporter icsImporter;

    public UserSchedule(UUID userId) {
        this(UUID.randomUUID(), userId, new ArrayList<>()); // Ai generated line
    }

    public UserSchedule(UUID id, UUID userId, List<Event> events) {
        this.id = id;
        this.userId = userId;
        this.icsImporter = new IcsImporter();
        this.schedule = (events != null) ? new ArrayList<>(events) : new ArrayList<>(); // Ai generated line
        sortSchedule();
    }

    @Override
    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public ArrayList<Event> getSchedule() {
        return schedule;
    }

    public void addEvent(Event event) {

        this.schedule.add(event);

        sortSchedule();

    }

    public void addIcs(String url) {
        // ArrayList<Event> newEvents = icsImporter.fromUrl(url);
        // addEvents(newEvents);
    }

    public void addEvents(ArrayList<Event> events) {
        schedule.addAll(events);
        sortSchedule();
    }

    public void sortSchedule() {

        this.schedule.sort((a, b) -> a.getStart().compareTo(b.getStart())); // Ai generated line

    }

    public void show_Schedule() {

        for (Event e : this.schedule) {

            e.show_event();

        }

    }

}