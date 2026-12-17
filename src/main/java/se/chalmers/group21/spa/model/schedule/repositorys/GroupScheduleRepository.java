package se.chalmers.group21.spa.model.schedule.repositorys;

import java.util.Optional;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
/**
 * GroupScheduleRepository is an interface that describes how group schedules
 * are saved to and loaded from storage. It is implemented by
 * GroupScheduleRepoAPI, which uses the Supabase database, and by
 * InMemoryGroupScheduleRepository, which keeps the data in memory for testing.
 *
 * @author Fredrik Nilsson
 */

public interface GroupScheduleRepository {

    void save(GroupSchedule schedule);

    Optional<GroupSchedule> findById(UUID id);

    Optional<GroupSchedule> findByGroupId(UUID groupId);

    void delete(UUID id);
}