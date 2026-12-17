package se.chalmers.group21.spa.model.persistence.memory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.repositorys.GroupScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
/**
 * InMemoryGroupScheduleRepository is a temporary repository used in testing.
 * Instead of storing the data in a database, it keeps the group schedules
 * in a HashMap. The data is lost when the program is closed.
 *
 * @author Fredrik Nilsson
 */

public class InMemoryGroupScheduleRepository implements GroupScheduleRepository {

    private final Map<UUID, GroupSchedule> schedules = new HashMap<>();

    @Override
    public void save(GroupSchedule schedule) {
        schedules.put(schedule.getId(), schedule);
    }

    @Override
    public Optional<GroupSchedule> findById(UUID id) {
        return Optional.ofNullable(schedules.get(id));
    }

    @Override
    public Optional<GroupSchedule> findByGroupId(UUID groupId) {
        for (GroupSchedule schedule : schedules.values()) {
            if (schedule.getGroupId().equals(groupId)) {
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