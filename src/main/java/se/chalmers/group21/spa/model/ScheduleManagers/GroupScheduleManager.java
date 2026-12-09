package se.chalmers.group21.spa.model.ScheduleManagers;

import se.chalmers.group21.spa.model.schedule.GroupSchedule;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import se.chalmers.group21.spa.model.schedule.Event;

public class GroupScheduleManager {

    private final Map<UUID, GroupSchedule> groupSchedules = new HashMap<>();

    public void addGroupSchedule(GroupSchedule groupSchedule) {
        groupSchedules.put(groupSchedule.getGroupId(), groupSchedule);
    }

    // TODO: Create a fake event
    public GroupSchedule getGroupScheduleByGroupId(UUID groupId) {
        return groupSchedules.computeIfAbsent(groupId, id -> new GroupSchedule(id));
    }

    // AI-generated (Claude): not all of the funcktion
    public Event bookMeeting(UUID groupId, LocalDateTime start, LocalDateTime end, String name) {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("The meeting must end after it starts");
        }
        Event meeting = new Event(start, end, name, "Group meeting", null);
        getGroupScheduleByGroupId(groupId).addEvent(meeting);
        return meeting;
    }

    public List<Event> getBookedMeetings(UUID groupId) {
        return getGroupScheduleByGroupId(groupId).getSchedule();
    }
}