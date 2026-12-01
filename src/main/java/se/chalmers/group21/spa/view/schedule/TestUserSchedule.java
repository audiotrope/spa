package se.chalmers.group21.spa.view.schedule;

import java.time.LocalDateTime;
import java.util.ArrayList;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.chalmers.group21.spa.model.schedule.Event;

public class TestUserSchedule {

    public static void main(String[] args) {
        Application.launch(TestApp.class, args);
    }

    // AI-genererad (Claude): liten JavaFX-app som visar schemat med testdata
    public static class TestApp extends Application {
        @Override
        public void start(Stage stage) {

            // AI-genererad (Claude): påhittade events för att testa vyn
            ArrayList<Event> testEvents = new ArrayList<>();

            testEvents.add(new Event(
                    LocalDateTime.of(2026, 11, 30, 9, 0), // start: måndag 09:00
                    LocalDateTime.of(2026, 11, 30, 10, 30), // slut: måndag 10:30
                    "Föreläsning", "Plugg", new ArrayList<>()));

            testEvents.add(new Event(
                    LocalDateTime.of(2026, 12, 1, 13, 0), // tisdag 13:00
                    LocalDateTime.of(2026, 12, 1, 15, 0), // tisdag 15:00
                    "Grupparbete", "Plugg", new ArrayList<>()));

            testEvents.add(new Event(
                    LocalDateTime.of(2026, 12, 3, 7, 0), // torsdag 07:00
                    LocalDateTime.of(2026, 12, 3, 8, 30), // torsdag 08:30
                    "Gym", "Träning", new ArrayList<>()));

            UserScheduleview view = new UserScheduleview(testEvents);

            stage.setTitle("UserScheduleview");
            stage.setScene(new Scene(view.createView(), 800, 600));
            stage.show();
        }
    }
}