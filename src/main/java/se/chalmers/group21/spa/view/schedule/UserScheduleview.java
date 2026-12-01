package se.chalmers.group21.spa.view.schedule;

import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import se.chalmers.group21.spa.model.schedule.Event;

public class UserScheduleview {

    private String[] days = { "Måndag", "Tisdag", "Onsdag", "Torsdag", "Fredag" };
    private static final int START_HOUR = 7;
    private static final int END_HOUR = 19;
    private static final int HOUR_HEIGHT = 40;
    private static final int HEADER_HEIGHT = 50;
    private ArrayList<Event> events;
    private LocalDateTime today = LocalDateTime.now();

    public UserScheduleview(ArrayList<Event> events) {
        this.events = events;
    }

    public Parent createView() {

        HBox week = new HBox(10);
        week.setPadding(new Insets(10));

        // AI-genererad (Claude): kolumn med tider till vänster (07:00–19:00)
        Pane timeColumn = new Pane();
        timeColumn.setPrefWidth(50);
        for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
            Label time = new Label(String.format("%02d:00", hour));
            // namnrutan + mellanrummet 10 + timmar ner, minus 8 så att texten hamnar mitt
            // på linjen
            time.setLayoutY(HEADER_HEIGHT + 10 + (hour - START_HOUR) * HOUR_HEIGHT - 8);
            timeColumn.getChildren().add(time);
        }
        week.getChildren().add(timeColumn);

        for (String day : days) {
            Label dayLabel = new Label(day);
            String todayName = today.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("sv"));

            System.err.println(todayName);
            System.err.println(day.toLowerCase());
            System.err.println((day.toLowerCase()).equalsIgnoreCase(todayName));

            if ((day.toLowerCase()).equalsIgnoreCase(todayName)) {

                dayLabel.setStyle(
                        "-fx-font-size: 20px; -fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 10; -fx-font-weight: bold;");
            } else {
                dayLabel.setStyle(
                        "-fx-font-size: 20px; -fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 10;");
            }

            dayLabel.setPrefWidth(120);
            dayLabel.setAlignment(Pos.CENTER);
            // AI-genererad (Claude): låst höjd så att tiderna linjerar med rutan
            dayLabel.setMinHeight(HEADER_HEIGHT);
            dayLabel.setMaxHeight(HEADER_HEIGHT);

            Pane dayBox = new Pane();
            dayBox.setStyle(
                    "-fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
            // AI-genererad (Claude): höjden räknas ut från antal timmar
            dayBox.setPrefSize(120, (END_HOUR - START_HOUR) * HOUR_HEIGHT);
            dayBox.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            dayBox.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

            // AI-genererad (Claude): en tunn linje för varje timme
            for (int hour = START_HOUR + 1; hour < END_HOUR; hour++) {
                double y = (hour - START_HOUR) * HOUR_HEIGHT;
                Line line = new Line(0, y, 120, y);
                line.setStroke(Color.web("#e0e6ea"));
                dayBox.getChildren().add(line);
            }

            VBox singleDay = new VBox(10, dayLabel, dayBox);
            week.getChildren().add(singleDay);
        }

        StackPane root = new StackPane(week);

        return root;
    }
}