package se.chalmers.group21.spa;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.schedule.ScheduleController;
import se.chalmers.group21.spa.model.schedule.managers.GroupScheduleManager;
import se.chalmers.group21.spa.model.schedule.managers.ScheduleManager;
import se.chalmers.group21.spa.model.schedule.managers.UserScheduleManager;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryGroupScheduleRepository;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryUserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.Event;

// AI-generated (Claude): tests ScheduleController and the schedule views together, in memory.
// Two users in one group: a meeting booked in the group tab should show up in both users' tabs.
public class TestScheduleController {

    public static void main(String[] args) {
        Application.launch(TestApp.class, args);
    }

    public static class TestApp extends Application {

        @Override
        public void start(Stage stage) {
            UserScheduleManager userManager = new UserScheduleManager(new InMemoryUserScheduleRepository());
            GroupScheduleManager groupManager = new GroupScheduleManager(new InMemoryGroupScheduleRepository());

            ScheduleManager scheduleManager = new ScheduleManager(userManager, groupManager);
            ScheduleController controller = new ScheduleController(scheduleManager, userManager, groupManager);

            UUID alice = UUID.randomUUID();
            UUID bob = UUID.randomUUID();
            UUID group = UUID.randomUUID();

            // test events in the current week
            LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
            userManager.addUserEvent(alice, event(monday, 9, 11, "OOP lecture", "Lecture"));
            userManager.addUserEvent(alice, event(monday.plusDays(2), 13, 15, "Math", "Lecture"));
            userManager.addUserEvent(bob, event(monday, 13, 14, "Dentist", "Personal"));
            userManager.addUserEvent(bob, event(monday.plusDays(1), 8, 12, "Lab", "Study"));
            userManager.addUserEvent(bob, event(monday.plusDays(3), 10, 12, "Work", "Work"));

            scheduleManager.joinGroup(group, alice);
            scheduleManager.joinGroup(group, bob);

            Tab groupTab = new Tab("Group");
            Tab aliceTab = new Tab("Alice");
            Tab bobTab = new Tab("Bob");

            // each tab is built again when it is selected, so a booking made in another tab
            // is shown
            groupTab.setOnSelectionChanged(e -> {
                if (groupTab.isSelected()) {
                    groupTab.setContent(controller.createGroupScheduleSection(group));
                }
            });
            aliceTab.setOnSelectionChanged(e -> {
                if (aliceTab.isSelected()) {
                    aliceTab.setContent(controller.createUserScheduleSection(alice));
                }
            });
            bobTab.setOnSelectionChanged(e -> {
                if (bobTab.isSelected()) {
                    bobTab.setContent(controller.createUserScheduleSection(bob));
                }
            });

            groupTab.setContent(controller.createGroupScheduleSection(group));

            TabPane tabs = new TabPane(groupTab, aliceTab, bobTab);
            tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

            stage.setTitle("Schedule test");
            stage.setScene(new Scene(tabs, 1100, 800));
            stage.show();
        }

        // AI-generated (Claude): helper so that each test event is one short line
        private Event event(LocalDate date, int startHour, int endHour, String name, String activity) {
            return new Event(date.atTime(startHour, 0), date.atTime(endHour, 0),
                    name, activity, new ArrayList<>());
        }
    }
}