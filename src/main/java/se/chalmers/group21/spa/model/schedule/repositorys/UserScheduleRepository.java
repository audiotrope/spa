package se.chalmers.group21.spa.model.schedule.repositorys;

import java.util.Optional;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;

public interface UserScheduleRepository {

    void save(UserSchedule schedule);

    Optional<UserSchedule> findById(UUID id);

    Optional<UserSchedule> findByUserId(UUID userId);

    void delete(UUID id);
}