package se.chalmers.group21.spa.view.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.chalmers.group21.spa.model.schedule.Event;
import se.chalmers.group21.spa.model.schedule.GroupSchedule;

// AI-genererad (Claude): testar GroupScheduleView med tre påhittade gruppmedlemmar
public class TestGroupSchedule {

    public static void main(String[] args) {
        Application.launch(TestApp.class, args);
    }

    public static class TestApp extends Application {
        @Override
        public void start(Stage stage) {
            GroupSchedule groupSchedule = new GroupSchedule(UUID.randomUUID(), createMembers());
            GroupScheduleView view = new GroupScheduleView(groupSchedule);

            // gör samma sak som ScheduleController ska göra senare:
            // skriv ut bokningen, lägg in den i gruppens schema och rita om
            view.setOnBook(booked -> {
                System.out.println("Bokat:");
                booked.show_event();
                groupSchedule.addEvent(booked);
                view.refresh();
            });

            stage.setTitle("GroupScheduleView");
            stage.setScene(new Scene(view.createView(), 800, 600));
            stage.show();
        }

        // tre medlemmar med events förra, denna och de två kommande veckorna
        private ArrayList<ArrayList<Event>> createMembers() {
            ArrayList<Event> anna = new ArrayList<>();
            ArrayList<Event> erik = new ArrayList<>();
            ArrayList<Event> sara = new ArrayList<>();

            LocalDate thisMonday = LocalDate.now().with(DayOfWeek.MONDAY);

            for (int week = -1; week <= 2; week++) {
                LocalDate monday = thisMonday.plusWeeks(week);

                anna.add(event(monday, 9, 0, 11, 0, "Föreläsning"));
                anna.add(event(monday.plusDays(1), 13, 0, 15, 0, "Labb"));
                anna.add(event(monday.plusDays(3), 8, 0, 10, 0, "Gym"));

                erik.add(event(monday, 10, 0, 12, 0, "Jobb"));
                erik.add(event(monday.plusDays(2), 8, 0, 12, 0, "Tenta"));
                erik.add(event(monday.plusDays(4), 14, 0, 16, 0, "Möte"));

                // Sara har ett event som flyttar dag varje vecka, så att veckorna skiljer sig
                // åt
                sara.add(event(monday.plusDays(Math.floorMod(week, 5)), 15, 0, 16, 30, "Träning"));
                sara.add(event(monday.plusDays(3), 13, 30, 14, 0, "Kort möte")); // bara 30 min
            }

            // kantfall: helg ska inte påverka lediga tider
            anna.add(event(thisMonday.plusDays(5), 10, 0, 12, 0, "Lördag"));

            // kantfall: överlappande events från olika personer (Erik 10–12, Sara 11–13 på
            // tisdag)
            erik.add(event(thisMonday.plusDays(1), 10, 0, 12, 0, "Handledning"));
            sara.add(event(thisMonday.plusDays(1), 11, 0, 13, 0, "Seminarium"));

            ArrayList<ArrayList<Event>> members = new ArrayList<>();
            members.add(anna);
            members.add(erik);
            members.add(sara);
            return members;
        }

        private Event event(LocalDate date, int startHour, int startMinute,
                int endHour, int endMinute, String name) {
            return new Event(date.atTime(startHour, startMinute), date.atTime(endHour, endMinute),
                    name, "Test", new ArrayList<>());
        }
    }
}