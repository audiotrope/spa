package se.chalmers.group21.spa.model.ScheduleManagers;

import se.chalmers.group21.spa.model.schedule.GroupSchedule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GroupScheduleManager {

    private final Map<UUID, GroupSchedule> groupSchedules = new HashMap<>();

    public void addGroupSchedule(GroupSchedule groupSchedule) {
        groupSchedules.put(groupSchedule.getGroupId(), groupSchedule);
    }
    // TODO: Create a fake event
    public GroupSchedule getGroupScheduleByGroupId(UUID groupId) {
        return groupSchedules.computeIfAbsent(groupId, id -> new GroupSchedule(id, new ArrayList<>()));
    }
}