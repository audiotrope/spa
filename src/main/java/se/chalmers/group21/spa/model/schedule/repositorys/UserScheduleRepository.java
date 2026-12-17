package se.chalmers.group21.spa.model.schedule.repositorys;

import java.util.Optional;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
/**
 * UserScheduleRepository is an interface that describes how user schedules
 * are saved to and loaded from storage. It is implemented by
 * UserScheduleRepoAPI, which uses the Supabase database, and by
 * InMemoryUserScheduleRepository, which keeps the data in memory for testing.
 *
 * @author Fredrik Nilsson
 */

public interface UserScheduleRepository {

    void save(UserSchedule schedule);

    Optional<UserSchedule> findById(UUID id);

    Optional<UserSchedule> findByUserId(UUID userId);

    void delete(UUID id);
}