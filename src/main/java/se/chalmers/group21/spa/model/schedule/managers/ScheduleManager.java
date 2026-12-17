package se.chalmers.group21.spa.model.schedule.managers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import se.chalmers.group21.spa.model.schedule.entites.Event;
import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;


/**
 * ScheduleManager connects the user schedules and the group schedules.
 * It keeps track of which users are members of which groups, and uses
 * UserScheduleManager and GroupScheduleManager to combine their schedules.
 *
 * A user's calendar contains the user's own events and the meetings booked
 * in all of the user's groups. When a group schedule is shown, the calendars
 * of all its members are added to it, so that getMeetingTimes() only returns
 * times when every member is free, even if they have meetings in other groups.
 *
 * The method joinGroup() is only used in testing. In the app, the members
 * are set with setGroupMembers().
 *
 * Some of these methods have been made with help from AI (Claude), and I have
 * marked in the code where it has been used.
 *
 * @author Fredrik Nilsson
 */

// AI-generated
public class ScheduleManager {

    private final UserScheduleManager userScheduleManager;
    private final GroupScheduleManager groupScheduleManager;

    // groupId -> the userIds that are members. Temporary, until the Group class is
    // connected.
    private final Map<UUID, Set<UUID>> groupMembers = new HashMap<>();

    public ScheduleManager(UserScheduleManager userScheduleManager, GroupScheduleManager groupScheduleManager) {
        this.userScheduleManager = userScheduleManager;
        this.groupScheduleManager = groupScheduleManager;
    }

    // AI-generated (Claude): makes the user a member of the group's schedule
    public void joinGroup(UUID groupId, UUID userId) {
        groupMembers.computeIfAbsent(groupId, id -> new HashSet<>()).add(userId);
    }

    public List<Event> getMeetingTimes(UUID groupId) {
        return getGroupScheduleWithMembers(groupId).getMetingTimes();
    }

    // AI-generated (Claude): the user's own events plus booked meetings from all
    // the user's groups
    public List<Event> getUserCalendar(UUID userId) {
        List<Event> calendar = new ArrayList<>(userScheduleManager.getUserScheduleByUserId(userId).getSchedule());

        for (Map.Entry<UUID, Set<UUID>> entry : groupMembers.entrySet()) {
            if (entry.getValue().contains(userId)) {
                calendar.addAll(groupScheduleManager.getBookedMeetings(entry.getKey()));
            }
        }

        calendar.sort((a, b) -> a.getStart().compareTo(b.getStart()));
        return calendar;
    }

    // AI-generated (Claude): the group's schedule with all members' events added,
    // ready to show
    public GroupSchedule getGroupScheduleWithMembers(UUID groupId) {
        GroupSchedule stored = groupScheduleManager.getGroupScheduleByGroupId(groupId);

        GroupSchedule withMembers = new GroupSchedule(stored.getId(), groupId, stored.getSchedule());
        for (UUID userId : groupMembers.getOrDefault(groupId, Set.of())) {
            UserSchedule calendar = new UserSchedule(UUID.randomUUID(), userId,
                    new ArrayList<>(getUserCalendar(userId)));
            withMembers.addMemberSchedule(calendar);
        }
        return withMembers;
    }

    public void setGroupMembers(UUID groupId, Collection<UUID> userIds) {
        groupMembers.put(groupId, new HashSet<>(userIds));
    }

}