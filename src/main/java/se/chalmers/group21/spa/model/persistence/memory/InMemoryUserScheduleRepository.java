
package se.chalmers.group21.spa.model.persistence.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.repositorys.UserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
/**
 * InMemoryUserScheduleRepository is a temporary repository used in testing.
 * Instead of storing the data in a database, it keeps the user schedules
 * in a HashMap. The data is lost when the program is closed.
 *
 * @author Fredrik Nilsson
 */

public class InMemoryUserScheduleRepository implements UserScheduleRepository {

    private final Map<UUID, UserSchedule> schedules = new HashMap<>();

    @Override
    public void save(UserSchedule schedule) {
        schedules.put(schedule.getId(), schedule);
    }

    @Override
    public Optional<UserSchedule> findById(UUID id) {
        return Optional.ofNullable(schedules.get(id));
    }

    @Override
    public Optional<UserSchedule> findByUserId(UUID userId) {
        for (UserSchedule schedule : schedules.values()) {
            if (schedule.getUserId().equals(userId)) {
                return Optional.of(schedule);
            }
        }
        return Optional.empty();
    }

    @Override
    public void delete(UUID id) {
        schedules.remove(id);
    }
}