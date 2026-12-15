package se.chalmers.group21.spa.model.schedule.managers;

import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
import se.chalmers.group21.spa.model.schedule.repositorys.UserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.Event;

import java.util.HashMap;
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

    public void setOnAddEvent(Consumer<Event> onAddEvent) {
        this.onAddEvent = onAddEvent;
    }

    public void addUserSchedule(UserSchedule userSchedule) {
        userSchedules.put(userSchedule.getUserId(), userSchedule);
        userScheduleRepository.save(userSchedule);
    }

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