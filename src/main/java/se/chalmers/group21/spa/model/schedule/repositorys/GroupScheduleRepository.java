package se.chalmers.group21.spa.model.schedule.repositorys;

import java.util.Optional;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;

public interface GroupScheduleRepository {

    void save(GroupSchedule schedule);

    Optional<GroupSchedule> findById(UUID id);

    Optional<GroupSchedule> findByGroupId(UUID groupId);

    void delete(UUID id);
}