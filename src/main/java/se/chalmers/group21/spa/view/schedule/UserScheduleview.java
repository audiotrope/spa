package se.chalmers.group21.spa.view.schedule;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import se.chalmers.group21.spa.model.schedule.Event;

public class UserScheduleview extends GridPane {

    private String[] days = { "Måndag", "Tisdag", "Onsdag", "Torsdag", "Fredag" };
    private static final int START_HOUR = 7;
    private static final int END_HOUR = 19;
    private static final int HEADER_HEIGHT = 50;
    // AI-genererad (Claude): en rad i rutnätet = en halvtimme, 07–19 ger 24 rader
    private static final int SLOT_MINUTES = 30;
    private static final int SLOTS = (END_HOUR - START_HOUR) * 60 / SLOT_MINUTES;
    private ArrayList<Event> events;
    private LocalDateTime today = LocalDateTime.now();

    public UserScheduleview(ArrayList<Event> events) {
        this.events = events;
    }

    public Parent createView() {

        // AI-genererad (Claude): rutnät istället för HBox, så att allt ändrar storlek
        // med fönstret
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        setupColumnsAndRows(grid);

        // AI-genererad (Claude): tider i kolumn 0 (07:00–19:00)
        for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
            Label time = new Label(String.format("%02d:00", hour));
            if (hour < END_HOUR) {
                grid.add(time, 0, rowFor(hour, 0));
                GridPane.setValignment(time, VPos.TOP);
                time.setTranslateY(-8); // flytta upp texten så att den hamnar mitt på linjen
            } else {
                grid.add(time, 0, SLOTS); // 19:00 ligger längst ner på sista raden
                GridPane.setValignment(time, VPos.BOTTOM);
                time.setTranslateY(8);
            }
        }

        int column = 1; // AI-genererad (Claude): kolumn 0 är tiderna, dagarna börjar på 1
        for (String day : days) {
            Label dayLabel = new Label(day);
            String todayName = today.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("sv"));

            if ((day.toLowerCase()).equalsIgnoreCase(todayName)) {

                dayLabel.setStyle(
                        "-fx-font-size: 20px; -fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 10; -fx-font-weight: bold;");
            } else {
                dayLabel.setStyle(
                        "-fx-font-size: 20px; -fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 10;");
            }

            dayLabel.setAlignment(Pos.CENTER);
            // AI-genererad (Claude): fyll kolumnens bredd istället för fast bredd, och luft
            // under
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setMinHeight(HEADER_HEIGHT);
            dayLabel.setMaxHeight(HEADER_HEIGHT);
            GridPane.setMargin(dayLabel, new Insets(0, 0, 10, 0));
            grid.add(dayLabel, column, 0);

            Pane dayBox = new Pane();
            dayBox.setStyle(
                    "-fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
            // AI-genererad (Claude): rutan sträcker sig över alla tidsrader, ingen låst
            // storlek
            grid.add(dayBox, column, 1, 1, SLOTS);

            // AI-genererad (Claude): en tunn linje vid varje heltimme (ersätter Line)
            for (int hour = START_HOUR; hour < END_HOUR - 1; hour++) {
                Region hourLine = new Region();
                hourLine.setStyle("-fx-border-color: transparent transparent #e0e6ea transparent;");
                grid.add(hourLine, column, rowFor(hour, 0), 1, 2);
            }

            // AI-genererad (Claude): lägg in alla events som hör till den här dagen
            for (Event event : events) {
                String eventDay = event.getStart().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("sv"));
                if (day.equalsIgnoreCase(eventDay)) {
                    addEvent(grid, event, column);
                }
            }

            column++;
        }

        return grid;
    }

    // AI-genererad (Claude): kolumn 0 har fast bredd och dagarna delar lika på
    // resten.
    // Rad 0 är dagnamnen, sedan en rad per halvtimme som delar lika på höjden.
    private void setupColumnsAndRows(GridPane grid) {
        grid.getColumnConstraints().add(new ColumnConstraints(50));
        for (int i = 0; i < days.length; i++) {
            ColumnConstraints dayColumn = new ColumnConstraints();
            dayColumn.setHgrow(Priority.ALWAYS);
            dayColumn.setMinWidth(60);
            dayColumn.setPrefWidth(120);
            grid.getColumnConstraints().add(dayColumn);
        }

        grid.getRowConstraints().add(new RowConstraints(HEADER_HEIGHT + 10));
        for (int i = 0; i < SLOTS; i++) {
            RowConstraints slot = new RowConstraints();
            slot.setVgrow(Priority.ALWAYS);
            slot.setMinHeight(10);
            slot.setPrefHeight(20);
            grid.getRowConstraints().add(slot);
        }
    }

    // AI-genererad (Claude): räknar ut vilken rad ett klockslag hamnar på
    private int rowFor(int hour, int minute) {
        int minutesFromStart = (hour - START_HOUR) * 60 + minute;
        return 1 + minutesFromStart / SLOT_MINUTES; // +1 eftersom rad 0 är dagnamnen
    }

    // AI-genererad (Claude): lägger ett event på rätt rader i rätt kolumn
    private void addEvent(GridPane grid, Event event, int column) {
        int startRow = rowFor(event.getStart().getHour(), event.getStart().getMinute());
        int endRow = rowFor(event.getEnd().getHour(), event.getEnd().getMinute());

        if (startRow < 1 || startRow > SLOTS) {
            return; // eventet börjar utanför 07–19
        }
        int span = Math.max(1, endRow - startRow);
        span = Math.min(span, SLOTS + 1 - startRow); // klipp om det går förbi 19:00

        EventView eventView = new EventView(event);
        GridPane.setMargin(eventView, new Insets(2, 4, 2, 4));
        grid.add(eventView, column, startRow, 1, span);
    }
}