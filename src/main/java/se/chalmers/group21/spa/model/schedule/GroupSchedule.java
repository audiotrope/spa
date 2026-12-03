package se.chalmers.group21.spa.model.schedule;

import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class GroupSchedule implements Schedule {

    private ArrayList<Event> schedule;

    private final UUID id;
    private final UUID groupId;

    public GroupSchedule(UUID groupId, ArrayList<ArrayList<Event>> grupp_Schedules) { // ÄNDRAT: ny grupp, tar bort
                                                                                      // oanvänt id
        this(UUID.randomUUID(), groupId, grupp_Schedules);
    }

    public GroupSchedule(UUID id, UUID groupId, ArrayList<ArrayList<Event>> grupp_Schedules) { // grupp Schedule

        this.schedule = new ArrayList<Event>();
        this.id = id;
        this.groupId = groupId;

        for (ArrayList<Event> grupp_Memer_Schedule : grupp_Schedules) {

            this.schedule.addAll(grupp_Memer_Schedule);

        }

        sortSchedule();

    }

    @Override
    public UUID getId() {
        return id;
    }

    public UUID getGroupId() {
        return groupId;
    }

    public ArrayList<Event> getSchedule() {
        return schedule;
    }

    public ArrayList<Event> getMetingTimes() {

        ArrayList<Event> meetingschedule = new ArrayList<Event>();

        // AI-genererad (Claude): tomt schema = den här veckan, annars första till sista
        // eventets vecka
        LocalDate from;
        LocalDate to;

        if (this.schedule.isEmpty()) {
            from = LocalDate.now().with(DayOfWeek.MONDAY);
            to = from.plusDays(4); // fredag
        } else {
            // schedule är sorterad på starttid, så första och sista eventet ger intervallet
            from = this.schedule.get(0).getStart().toLocalDate().with(DayOfWeek.MONDAY);
            to = this.schedule.get(this.schedule.size() - 1).getStart().toLocalDate().with(DayOfWeek.FRIDAY);
        }

        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {

            if (day.getDayOfWeek() == DayOfWeek.SATURDAY || day.getDayOfWeek() == DayOfWeek.SUNDAY) {
                continue;
            }

            LocalDateTime beforeEnd = day.atTime(8, 0); // ledig från och med
            LocalDateTime dayEnd = day.atTime(17, 0);

            for (Event e : this.schedule) {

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

    public void addEvent(Event event) {

        this.schedule.add(event);

        sortSchedule();

    }

    public void sortSchedule() {

        this.schedule.sort((a, b) -> a.getStart().compareTo(b.getStart())); // Ai generated line

    }

    public void show_MetingTimes() {

        for (Event e : this.getMetingTimes()) {

            e.show_event();

        }

    }

    public static void main(String[] args) {

    }

}