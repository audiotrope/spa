package se.chalmers.group21.spa.model.schedule.managers;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.entites.Event;
import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
import se.chalmers.group21.spa.model.schedule.repositorys.GroupScheduleRepository;

public class GroupScheduleManager {

    private final Map<UUID, GroupSchedule> groupSchedules = new HashMap<>();
    private GroupSchedule groupSchedule;

    private final GroupScheduleRepository groupScheduleRepository;

    public GroupScheduleManager(GroupScheduleRepository groupScheduleRepository) {
        this.groupScheduleRepository = groupScheduleRepository;
    }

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

    // AI-generated (Claude): saves a meeting that was already created, e.g. in
    // BookingView
    public void addBookedMeeting(UUID groupId, Event meeting) {
        if (!meeting.getEnd().isAfter(meeting.getStart())) {
            throw new IllegalArgumentException("The meeting must end after it starts");
        }
        getGroupScheduleByGroupId(groupId).addEvent(meeting);
    }

}