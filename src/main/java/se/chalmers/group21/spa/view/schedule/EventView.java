package se.chalmers.group21.spa.view.schedule;

import java.time.format.DateTimeFormatter;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.shape.Rectangle;
import se.chalmers.group21.spa.model.schedule.entites.Event;
/**
 * EventView shows one event in the schedule as a small box with the name
 * and the time of the event. Group meetings are shown in peach, and the
 * user's own events are shown in blue, both with a darker stripe on the
 * left side. The box can grow and shrink to fit the schedule, and any text
 * that does not fit is cut off.
 *
 * This JavaFX class has been fully generated with AI (Claude) and has been
 * reviewed by Fredrik Nilsson, as the course requires.
 *
 * @author Fredrik Nilsson
 */

// AI-generated
public class EventView extends GridPane {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    // AI-generated (Claude): must match the activity that
    // GroupScheduleManager.bookMeeting uses
    private static final String GROUP_MEETING = "Group meeting";

    public EventView(Event event) {
        Label name = new Label(event.getEventName());
        // AI-generated (Claude): dark text that is easy to read on the light colors
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1f2d3d;");

        Label time = new Label(event.getStart().format(TIME_FORMAT)
                + " – " + event.getEnd().format(TIME_FORMAT));
        time.setStyle("-fx-font-size: 12px; -fx-text-fill: #45556b;");

        add(name, 0, 0); // column 0, row 0
        add(time, 0, 1); // column 0, row 1

        setPadding(new Insets(6, 6, 6, 10)); // extra space on the left for the stripe

        // AI-generated (Claude): beige for booked group meetings, blue for the user's
        // own events.
        // Two background layers: the dark one shows as a 4 px stripe on the left.
        boolean groupMeeting = GROUP_MEETING.equals(event.getActivity());
        String stripe = groupMeeting ? "#7a5230" : "#3a5a85";
        String fill = groupMeeting ? "#ecdfc8" : "#cfe2f6";
        setStyle("-fx-background-color: " + stripe + ", " + fill + ";"
                + "-fx-background-insets: 0, 0 0 0 4;"
                + "-fx-background-radius: 6, 0 6 6 0;");

        // AI-generated (Claude): text that does not fit is cut off instead of spilling
        // outside
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        // no fixed size: the box can shrink and grow freely
        setMinSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    }
}