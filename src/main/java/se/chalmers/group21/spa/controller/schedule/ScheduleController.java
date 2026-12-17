package se.chalmers.group21.spa.controller.schedule;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import javafx.scene.Node;
import se.chalmers.group21.spa.model.schedule.ScheduleImport;
import se.chalmers.group21.spa.model.schedule.entites.Event;
import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
import se.chalmers.group21.spa.model.schedule.managers.GroupScheduleManager;
import se.chalmers.group21.spa.model.schedule.managers.ScheduleManager;
import se.chalmers.group21.spa.model.schedule.managers.UserScheduleManager;
import se.chalmers.group21.spa.model.schedule.providers.IcsImporter;
import se.chalmers.group21.spa.model.user.User;
import se.chalmers.group21.spa.view.SectionView;
import se.chalmers.group21.spa.view.schedule.GroupScheduleView;
import se.chalmers.group21.spa.view.schedule.UserScheduleView;
import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.group.Group;

/**
 * ScheduleController connects the schedule views with the model.
 * It creates the schedule sections for the group page and the profile page,
 * and when the user books a meeting or adds an event, it saves the change
 * through the managers and updates the view. Before a schedule is shown,
 * it updates the list of group members so that the free times are correct.
 *
 * Some of these methods were made with help from AI (Claude), and I have
 * marked in the code where it has been used.
 *
 * @author Fredrik Nilsson
 */

public class ScheduleController {

    private final ScheduleManager scheduleManager;
    private final UserScheduleManager userScheduleManager;
    private final GroupScheduleManager groupScheduleManager;
    private Node view;
    public Node getView() {
        return view;
    }

    public ScheduleController(ScheduleManager scheduleManager, UserScheduleManager userScheduleManager,
            GroupScheduleManager groupScheduleManager) {
        this.scheduleManager = scheduleManager;
        this.userScheduleManager = userScheduleManager;
        this.groupScheduleManager = groupScheduleManager;
    }

    // AI-generated (Claude): schedule tab for a group, with free times and booked
    // meetings
    public SectionView createGroupScheduleSection(UUID groupId) {
        GroupScheduleView groupView = new GroupScheduleView(scheduleManager.getGroupScheduleWithMembers(groupId));

        // a booked meeting is saved in the group, then the view gets a fresh copy with
        // the new meeting
        groupView.setOnBook(meeting -> {
            groupScheduleManager.addBookedMeeting(groupId, meeting);
            groupView.refresh(scheduleManager.getGroupScheduleWithMembers(groupId));
        });

        return new SectionView("Schedule", "Here you can see when the whole group is free", groupView.createView());
    }

    // AI-generated (Claude): schedule tab for a user, with the user's own events.
    // The user's schedule is created if it does not exist yet.
    public Node createUserScheduleSection(UUID userId) {
        UserScheduleView view = new UserScheduleView(new ArrayList<>(scheduleManager.getUserCalendar(userId)));

        view.setOnAddEvent(event -> {
            userScheduleManager.addUserEvent(userId, event);
            view.refresh(scheduleManager.getUserCalendar(userId));
        });

       
        view.setOnIcsImport(link -> {
            ArrayList<Event> newEvents = icsImporter.fromUrl(link);
            for (Event evt : newEvents) {
                userScheduleManager.addUserEvent(userId, evt);
            }
            view.refresh(scheduleManager.getUserCalendar(userId));
        });

        return new SectionView("My schedule", "Your own events", view.createView());
    }

    public Node createGroupScheduleSection(Group group) {
        updateMembers(group);
        return createGroupScheduleSection(group.getGroupCode());
    }

    // AI-generated (Claude): schedule tab for a real user. The members of all the
    // user's groups are read
    // first, so that the groups' booked meetings are shown.
    public Node createUserScheduleSection(User user, Collection<Group> groups) {
        for (Group group : groups) {
            updateMembers(group);
        }
        return createUserScheduleSection(user.getUserId());
    }

    // AI-generated (Claude): tells ScheduleManager who the members of the group are
    private void updateMembers(Group group) {
        List<UUID> memberIds = new ArrayList<>();
        for (User member : group.getMembers().keySet()) {
            memberIds.add(member.getUserId());
        }
        scheduleManager.setGroupMembers(group.getGroupCode(), memberIds);
    }

}