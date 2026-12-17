package se.chalmers.group21.spa.model.schedule.managers;

import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
import se.chalmers.group21.spa.model.schedule.repositorys.UserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.Event;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * UserScheduleManager handles the user schedules. It loads a user's
 * schedule from the repository (or creates a new one if it does not exist),
 * keeps it in memory, and saves the schedule again when an event is added.
 *
 * Some of these methods have been made with help from AI (Claude), and I have
 * marked in the code where it has been used.
 *
 * @author Fredrik Nilsson
 */

public class UserScheduleManager {

    private final Map<UUID, UserSchedule> userSchedules = new HashMap<>();
    private Consumer<Event> onAddEvent = event -> System.out.println("New event: " + event.getEventName());

    private final UserScheduleRepository userScheduleRepository;

    public UserScheduleManager(UserScheduleRepository userScheduleRepository) {
        this.userScheduleRepository = userScheduleRepository;
    }

    public void setOnAddEvent(Consumer<Event> onAddEvent) {
        this.onAddEvent = onAddEvent;
    }

    public void addUserSchedule(UserSchedule userSchedule) {
        userSchedules.put(userSchedule.getUserId(), userSchedule);
        userScheduleRepository.save(userSchedule);
    }

    // Partly AI-generated
    public UserSchedule getUserScheduleByUserId(UUID userId) {
        return userSchedules.computeIfAbsent(userId, id -> userScheduleRepository.findByUserId(id).orElseGet(() -> {
            UserSchedule newSchedule = new UserSchedule(id);
            userScheduleRepository.save(newSchedule);
            return newSchedule;
        }));
    }

    public void addUserEvent(UUID userId, Event event) {
        UserSchedule schedule = getUserScheduleByUserId(userId);
        schedule.addEvent(event);
        userScheduleRepository.save(schedule);
    }

}