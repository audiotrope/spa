package se.chalmers.group21.spa;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.managers.GroupScheduleManager;
import se.chalmers.group21.spa.model.schedule.managers.ScheduleManager;
import se.chalmers.group21.spa.model.schedule.managers.UserScheduleManager;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryGroupScheduleRepository;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryUserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.Event;

// AI-generated (Claude): tests the schedule managers in memory, without database, User or Group
public class TestScheduleMemory {

    public static void main(String[] args) {

        UserScheduleManager userManager = new UserScheduleManager(new InMemoryUserScheduleRepository());
        GroupScheduleManager groupManager = new GroupScheduleManager(new InMemoryGroupScheduleRepository());
        ScheduleManager scheduleManager = new ScheduleManager(userManager, groupManager);

        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();
        UUID group = UUID.randomUUID();

        // Monday 14 December 2026
        LocalDateTime monday = LocalDateTime.of(2026, 12, 14, 0, 0);

        // 1. Personal events
        userManager.addUserEvent(alice, new Event(
                monday.withHour(10), monday.withHour(12),
                "OOP", "Lecture", new ArrayList<>(List.of("HA2"))));
        userManager.addUserEvent(bob, new Event(
                monday.withHour(13), monday.withHour(15),
                "Dentist", "Personal", null));

        // 2. Both join the group
        scheduleManager.joinGroup(group, alice);
        scheduleManager.joinGroup(group, bob);

        System.out.println("=== Free times on Monday (expected 08-10, 12-13, 15-17) ===");
        printMonday(scheduleManager.getMeetingTimes(group), monday);

        // 3. Book a meeting 08-09
        groupManager.bookMeeting(group, monday.withHour(8), monday.withHour(9), "Planning");

        System.out.println("\n=== Free times after booking 08-09 (expected 09-10, 12-13, 15-17) ===");
        printMonday(scheduleManager.getMeetingTimes(group), monday);

        // 4. Each user's calendar should show the booked meeting
        System.out.println("\n=== Alice's calendar (expected Planning 08:00, OOP 10:00) ===");
        printCalendar(scheduleManager.getUserCalendar(alice));

        System.out.println("\n=== Bob's calendar (expected Planning 08:00, Dentist 13:00) ===");
        printCalendar(scheduleManager.getUserCalendar(bob));

        // 5. A meeting that ends before it starts should be rejected
        System.out.println("\n=== Invalid booking (expected an error message) ===");
        try {
            groupManager.bookMeeting(group, monday.withHour(11), monday.withHour(10), "Wrong");
            System.out.println("FAIL: the invalid meeting was booked");
        } catch (IllegalArgumentException e) {
            System.out.println("OK: " + e.getMessage());
        }
    }

    private static void printMonday(List<Event> events, LocalDateTime monday) {
        for (Event e : events) {
            if (e.getStart().toLocalDate().equals(monday.toLocalDate())) {
                System.out.println(e.getStart().toLocalTime() + " - " + e.getEnd().toLocalTime());
            }
        }
    }

    private static void printCalendar(List<Event> events) {
        for (Event e : events) {
            System.out.println(e.getStart().toLocalTime() + " " + e.getEventName());
        }
    }
}