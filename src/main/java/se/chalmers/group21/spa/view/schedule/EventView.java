package se.chalmers.group21.spa.view.schedule;

import java.time.format.DateTimeFormatter;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import se.chalmers.group21.spa.model.schedule.Event;

// AI-genererad (Claude): visar ett event som en grön ruta som fyller den plats den får
public class EventView extends GridPane {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public EventView(Event event) {
        Label name = new Label(event.getEventName());
        name.setStyle("-fx-font-weight: bold;");

        Label time = new Label(event.getStart().format(TIME_FORMAT)
                + " – " + event.getEnd().format(TIME_FORMAT));

        add(name, 0, 0); // kolumn 0, rad 0
        add(time, 0, 1); // kolumn 0, rad 1

        setPadding(new Insets(6));
        setStyle("-fx-background-color: #20e35e; -fx-background-radius: 12;");

        // ingen låst storlek: rutan får krympa och växa fritt
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    }
}