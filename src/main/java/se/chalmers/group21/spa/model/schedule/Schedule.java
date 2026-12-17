package se.chalmers.group21.spa.model.schedule;

import se.chalmers.group21.spa.model.schedule.entites.Event;

import java.util.ArrayList;
import java.util.UUID;
/**
 * This is an Interface used in both UserSchedule and GroupSchedule,
 * this opens the possibility for the rest of the code handle both types of
 * schedules in the same way.
 *
 * @author Fredrik Nilsson
 */

public interface Schedule {

    UUID getId();

    ArrayList<Event> getSchedule();

    void addEvent(Event event);

}