package se.chalmers.group21.spa.model.schedule.entites;

import se.chalmers.group21.spa.model.schedule.Schedule;

import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
/**
 * GroupSchedule is the schedule of a group and is connected to the Group
 * class via a UUID. Its main function is getMetingTimes(), which takes all
 * of the members' schedules along with its own bookedEvents and calculates
 * which times are free for booking between 08:00 and 17:00 for each day.
 *
 * This code is written by hand, but the method getMetingTimes() got a little
 * help with its structure from AI (Claude).
 *
 * @author Fredrik Nilsson
 */

public class GroupSchedule implements Schedule {

    private final ArrayList<Event> bookedEvents;
    private final ArrayList<Event> memberEvents;

    private final UUID id;
    private final UUID groupId;

    public GroupSchedule(UUID groupId) {
        this(UUID.randomUUID(), groupId, new ArrayList<>());
    }

    public GroupSchedule(UUID id, UUID groupId, List<Event> bookedEvents) {
        this.id = id;
        this.groupId = groupId;
        this.bookedEvents = (bookedEvents != null) ? new ArrayList<>(bookedEvents) : new ArrayList<>();
        this.memberEvents = new ArrayList<>();
        sortSchedule(this.bookedEvents);
    }

    @Override
    public UUID getId() {
        return id;
    }

    public UUID getGroupId() {
        return groupId;
    }

    public ArrayList<Event> getSchedule() {
        return new ArrayList<>(bookedEvents);
    }

    public void addMemberSchedule(Schedule memberSchedule) {
        memberEvents.addAll(memberSchedule.getSchedule());
    }

    public ArrayList<Event> getMetingTimes() {

        ArrayList<Event> allEvents = new ArrayList<>(bookedEvents);
        allEvents.addAll(memberEvents);
        sortSchedule(allEvents);

        ArrayList<Event> meetingschedule = new ArrayList<Event>();

        LocalDate from;
        LocalDate to;

        if (allEvents.isEmpty()) {
            from = LocalDate.now().with(DayOfWeek.MONDAY);
            to = from.plusDays(4); // fredag
        } else {
            from = allEvents.get(0).getStart().toLocalDate().with(DayOfWeek.MONDAY);
            to = allEvents.get(allEvents.size() - 1).getStart().toLocalDate().with(DayOfWeek.FRIDAY);
        }

        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {

            if (day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }

            LocalDateTime beforeEnd = day.atTime(8, 0); // ledig från och med
            LocalDateTime dayEnd = day.atTime(17, 0);

            for (Event e : allEvents) {

                if (!e.getStart().toLocalDate().equals(day)) {
                    continue; // eventet är en annan dag
                }

                LocalDateTime start = e.getStart().isAfter(dayEnd) ? dayEnd : e.getStart();
                if (start.isAfter(beforeEnd)) { // lucka före eventet
                    meetingschedule.add(new Event(beforeEnd, start, null, null, null));
                }

                if (e.getEnd().isAfter(beforeEnd)) { // flyttar fram dagtiden
                    beforeEnd = e.getEnd();
                }
            }

            if (beforeEnd.isBefore(dayEnd)) { // resten av dagen fram till 17:00
                meetingschedule.add(new Event(beforeEnd, dayEnd, null, null, null));
            }
        }

        return meetingschedule;
    }

    public Optional<Event> getNextPossibleMeeting() {
        LocalDateTime now = LocalDateTime.now();

        for (Event e : getMetingTimes()) {
            if (e.getEnd().isAfter(now)) {
                return Optional.of(e);
            }
        }

        return Optional.empty();
    }

    public void addEvent(Event event) {
        this.bookedEvents.add(event);
        sortSchedule(this.bookedEvents);
    }

    // AI-genererad (Claude): private och tar listan som parameter
    private void sortSchedule(ArrayList<Event> events) {
        events.sort((a, b) -> a.getStart().compareTo(b.getStart())); // Ai generated line
    }

    public void show_MetingTimes() {

        for (Event e : this.getMetingTimes()) {

            e.show_event();

        }

    }

}