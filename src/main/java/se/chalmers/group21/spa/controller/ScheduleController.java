package se.chalmers.group21.spa.controller;

import java.util.ArrayList;
import java.util.UUID;

import javafx.scene.Node;
import java.util.List;
import se.chalmers.group21.spa.model.ScheduleManagers.GroupScheduleManager;
import se.chalmers.group21.spa.model.ScheduleManagers.ScheduleManager;
import se.chalmers.group21.spa.model.ScheduleManagers.UserScheduleManager;
import se.chalmers.group21.spa.view.SectionView;
import se.chalmers.group21.spa.view.schedule.GroupScheduleView;
import se.chalmers.group21.spa.view.schedule.UserScheduleView;
import se.chalmers.group21.spa.model.schedule.Event;

// AI-generated (Claude): builds the schedule tab for the group page and the user page,
// and decides what happens when the user adds an event or books a meeting
public class ScheduleController {

    private final ScheduleManager scheduleManager;
    private final UserScheduleManager userScheduleManager;
    private final GroupScheduleManager groupScheduleManager;

    public ScheduleController(ScheduleManager scheduleManager, UserScheduleManager userScheduleManager,
            GroupScheduleManager groupScheduleManager) {
        this.scheduleManager = scheduleManager;
        this.userScheduleManager = userScheduleManager;
        this.groupScheduleManager = groupScheduleManager;
    }

    // AI-generated (Claude): schedule tab for a group, with free times and booked
    // meetings
    public Node createGroupScheduleSection(UUID groupId) {
        GroupScheduleView view = new GroupScheduleView(scheduleManager.getGroupScheduleWithMembers(groupId));

        // a booked meeting is saved in the group, then the view gets a fresh copy with
        // the new meeting
        view.setOnBook(meeting -> {
            groupScheduleManager.addBookedMeeting(groupId, meeting);
            view.refresh(scheduleManager.getGroupScheduleWithMembers(groupId));
        });

        return new SectionView("Schedule", "Here you can see when the whole group is free", view.createView());
    }

    // AI-generated (Claude): schedule tab for a user, with own events and group
    // meetings
    public Node createUserScheduleSection(UUID userId) {
        UserScheduleView view = new UserScheduleView(new ArrayList<>(scheduleManager.getUserCalendar(userId)));

        // a new event is saved in the user's schedule, then the view gets the updated
        // calendar
        view.setOnAddEvent(event -> {
            userScheduleManager.addUserEvent(userId, event);
            view.refresh(scheduleManager.getUserCalendar(userId));
        });

        // TODO: import with IcsImporter when it is ready (lab partner)
        view.setOnIcsImport(link -> System.out.println("Import not ready yet: " + link));

        return new SectionView("My schedule", "Your own events and your groups' meetings", view.createView());
    }

}