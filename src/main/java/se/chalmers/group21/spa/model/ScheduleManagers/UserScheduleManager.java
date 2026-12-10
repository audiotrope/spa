package se.chalmers.group21.spa.model.ScheduleManagers;

import se.chalmers.group21.spa.model.schedule.UserSchedule;
import se.chalmers.group21.spa.model.interfaces.UserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.Event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

// AI-genererad (Claude): håller koll på användarnas scheman, sparar bara i minnet just nu
public class UserScheduleManager {

    private final Map<UUID, UserSchedule> userSchedules = new HashMap<>();
    private Consumer<Event> onAddEvent = event -> System.out.println("New event: " + event.getEventName());

    private final UserScheduleRepository userScheduleRepository;

    public UserScheduleManager(UserScheduleRepository userScheduleRepository) {
        this.userScheduleRepository = userScheduleRepository;
    }

    public void addUserSchedule(UserSchedule userSchedule) {
        userSchedules.put(userSchedule.getUserId(), userSchedule);
    }

    public UserSchedule getUserScheduleByUserId(UUID userId) {
        return userSchedules.computeIfAbsent(userId, id -> new UserSchedule(id));
    }

    // AI-generated (Claude): adds a personal event, e.g. a dentist appointment
    public void addUserEvent(UUID userId, Event event) {
        getUserScheduleByUserId(userId).addEvent(event);
    }

    public void setOnAddEvent(Consumer<Event> onAddEvent) {
        this.onAddEvent = onAddEvent;
    }

}