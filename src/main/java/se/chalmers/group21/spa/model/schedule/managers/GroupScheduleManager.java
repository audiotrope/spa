package se.chalmers.group21.spa.model.schedule.managers;

import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
import se.chalmers.group21.spa.model.schedule.repositorys.GroupScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.Event;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GroupScheduleManager {

    private final Map<UUID, GroupSchedule> groupSchedules = new HashMap<>();
    private GroupSchedule groupSchedule;

    private final GroupScheduleRepository groupScheduleRepository;

    public GroupScheduleManager(GroupScheduleRepository groupScheduleRepository) {
        this.groupScheduleRepository = groupScheduleRepository;
    }

    public void addGroupSchedule(GroupSchedule groupSchedule) {
        groupSchedules.put(groupSchedule.getGroupId(), groupSchedule);
        groupScheduleRepository.save(groupSchedule);
    }

    // ai
    public GroupSchedule getGroupScheduleByGroupId(UUID groupId) {
        return groupSchedules.computeIfAbsent(groupId, id -> groupScheduleRepository.findByGroupId(id).orElseGet(() -> {
            GroupSchedule newSchedule = new GroupSchedule(id);
            groupScheduleRepository.save(newSchedule);
            return newSchedule;
        }));
    }

    public List<Event> getBookedMeetings(UUID groupId) {
        return getGroupScheduleByGroupId(groupId).getSchedule();
    }

    public Event bookMeeting(UUID groupId, LocalDateTime start, LocalDateTime end, String name) {
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("The meeting must end after it starts");
        }
        Event meeting = new Event(start, end, name, "Group meeting", new ArrayList<>());
        GroupSchedule schedule = getGroupScheduleByGroupId(groupId);
        schedule.addEvent(meeting);
        groupScheduleRepository.save(schedule);
        return meeting;
    }

    // AI-generated (Claude): adds an already created meeting and saves the schedule
    public void addBookedMeeting(UUID groupId, Event meeting) {
        if (!meeting.getEnd().isAfter(meeting.getStart())) {
            throw new IllegalArgumentException("The meeting must end after it starts");
        }
        GroupSchedule schedule = getGroupScheduleByGroupId(groupId);
        schedule.addEvent(meeting);
        groupScheduleRepository.save(schedule);
    }

}