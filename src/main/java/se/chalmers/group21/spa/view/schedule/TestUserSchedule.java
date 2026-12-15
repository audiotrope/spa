package se.chalmers.group21.spa.view.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.ArrayList;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import se.chalmers.group21.spa.model.schedule.entites.Event;

public class TestUserSchedule {
    // AI-genererad (Claude): det mörka lagret som visas just nu (null om inget
    // visas)
    private StackPane overlay;

    public static void main(String[] args) {
        Application.launch(TestApp.class, args);
    }

    // AI-genererad (Claude): liten JavaFX-app som visar schemat med testdata
    public static class TestApp extends Application {
        @Override
        public void start(Stage stage) {
            UserScheduleView view = new UserScheduleView(createTestEvents());

            // testar att man kan bestämma utifrån vad som händer med ics-länken
            view.setOnIcsImport(link -> System.out.println("Testet fick länken: " + link));

            stage.setTitle("UserScheduleview");
            stage.setScene(new Scene(view.createView(), 800, 600));
            stage.show();
        }

        // AI-genererad (Claude): testevents för förra, denna och de två kommande
        // veckorna
        private ArrayList<Event> createTestEvents() {
            ArrayList<Event> events = new ArrayList<>();
            LocalDate thisMonday = LocalDate.now().with(DayOfWeek.MONDAY);

            for (int week = -1; week <= 2; week++) {
                LocalDate monday = thisMonday.plusWeeks(week);
                String w = " v" + monday.get(WeekFields.ISO.weekOfWeekBasedYear());

                events.add(event(monday, 9, 0, 10, 30, "Föreläsning" + w, "Plugg"));
                events.add(event(monday.plusDays(1), 13, 0, 15, 0, "Grupparbete" + w, "Plugg"));
                events.add(event(monday.plusDays(2), 10, 0, 10, 30, "Möte" + w, "Projekt")); // bara 30 min
                events.add(event(monday.plusDays(3), 7, 0, 8, 30, "Gym" + w, "Träning"));
                events.add(event(monday.plusDays(4), 16, 0, 18, 0, "Fika" + w, "Socialt"));

                // hamnar på olika dagar varje vecka, så att man ser skillnad när man bläddrar
                events.add(event(monday.plusDays(Math.floorMod(week, 5)), 11, 0, 12, 0, "Extra" + w, "Övrigt"));
            }

            // kantfall i den här veckan
            events.add(event(thisMonday.plusDays(2), 6, 0, 7, 30, "Tidig morgon", "Test")); // börjar före 07, ska inte
                                                                                            // synas
            events.add(event(thisMonday.plusDays(4), 18, 0, 20, 0, "Sen kväll", "Test")); // ska klippas vid 19:00
            events.add(event(thisMonday.plusDays(5), 10, 0, 12, 0, "Lördag", "Test")); // helg, ska inte synas

            return events;
        }

        // AI-genererad (Claude): hjälpmetod så att varje event blir en kort rad
        private Event event(LocalDate date, int startHour, int startMinute,
                int endHour, int endMinute, String name, String activity) {
            return new Event(date.atTime(startHour, startMinute), date.atTime(endHour, endMinute),
                    name, activity, new ArrayList<>());
        }
    }
}