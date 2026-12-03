package se.chalmers.group21.spa.model.ScheduleManagers;

import se.chalmers.group21.spa.model.schedule.UserSchedule;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// AI-genererad (Claude): håller koll på användarnas scheman, sparar bara i minnet just nu
public class UserScheduleManager {

    private final Map<UUID, UserSchedule> userSchedules = new HashMap<>();

    public void addUserSchedule(UserSchedule userSchedule) {
        userSchedules.put(userSchedule.getUserId(), userSchedule);
    }

    public UserSchedule getUserScheduleByUserId(UUID userId) {
        return userSchedules.computeIfAbsent(userId, id -> new UserSchedule(id));
    }
}