package se.chalmers.group21.spa.view.schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import se.chalmers.group21.spa.model.schedule.entites.Event;
/**
 * BookingView is a pop-up window where the user can book a group meeting in
 * a free time slot. It shows the day and the free time, and the user can
 * choose a start and an end time inside it, in 15-minute steps. The meeting
 * is one hour long by default. If no title is written, the meeting is called
 * "Group meeting". When the user clicks "Book", the meeting is sent back
 * through a callback, so the view does not change the model itself.
 *
 * This JavaFX class has been fully generated with AI (Claude) and has been
 * reviewed by Fredrik Nilsson, as the course requires.
 *
 * @author Fredrik Nilsson
 */
// AI-generated
public class BookingView extends GridPane {




    // AI-generated (Claude): same colors as AddEventView, plus the peach used for
    // group meetings
    private static final String TITLE_COLOR = "#1E3A5F";
    private static final String LABEL_COLOR = "#4A5A72";
    private static final String FIELD_COLOR = "#F4F1FB";
    private static final String FIELD_BORDER = "#D9D2EE";
    private static final String CANCEL_COLOR = "#ECE8F7";
    private static final String ERROR_COLOR = "#C0392B";
    private static final String FREE_COLOR = "#FDF6F0";
    private static final String FREE_BORDER = "#E3C4A8";
    private static final String FREE_TEXT = "#8A6A50";

    // AI-generated (Claude): must match the activity that EventView uses to show a
    // group meeting
    private static final String GROUP_MEETING = "Group meeting";
    private static final int STEP_MINUTES = 15;
    private static final int DEFAULT_MINUTES = 60;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final Event freeTime;
    private final LocalTime slotStart;
    private final LocalTime slotEnd;
    private final Consumer<Event> onBook;
    private final ComboBox<LocalTime> startBox = new ComboBox<>();
    private final ComboBox<LocalTime> endBox = new ComboBox<>();
    private final TextField titleField = textField();
    private final TextField locationField = textField();
    private final Label errorLabel = new Label();

    public BookingView(Event freeTime, Consumer<Event> onBook, Runnable onClose) {
        this.freeTime = freeTime;
        this.onBook = onBook;
        this.slotStart = freeTime.getStart().toLocalTime();
        this.slotEnd = freeTime.getEnd().toLocalTime();

        Label heading = new Label("Book meeting");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TITLE_COLOR + ";");

        // AI-generated (Claude): e.g. "Monday 14 Dec · free 10:30 – 13:00" in a light
        // peach chip
        String day = freeTime.getStart().format(DateTimeFormatter.ofPattern("EEEE d MMM", Locale.ENGLISH));
        Label freeChip = new Label(day + " · free "
                + slotStart.format(TIME_FORMAT) + " – " + slotEnd.format(TIME_FORMAT));
        freeChip.setStyle("-fx-background-color: " + FREE_COLOR + "; -fx-border-color: " + FREE_BORDER + ";"
                + "-fx-border-style: dashed; -fx-border-radius: 16; -fx-background-radius: 16;"
                + "-fx-text-fill: " + FREE_TEXT + "; -fx-font-size: 12px; -fx-padding: 5 12 5 12;");

        setupTimeBoxes();

        errorLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + ERROR_COLOR + ";");

        // a thin line between the times and the rest
        Region divider = new Region();
        divider.setStyle("-fx-border-color: " + FIELD_BORDER + "; -fx-border-width: 1 0 0 0;");
        divider.setMinHeight(1);
        GridPane.setMargin(divider, new Insets(14, 0, 4, 0));

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle(buttonStyle(CANCEL_COLOR, TITLE_COLOR));
        cancelButton.setOnAction(e -> onClose.run());

        Button bookButton = new Button("Book");
        bookButton.setStyle(buttonStyle(TITLE_COLOR, "white"));
        bookButton.setOnAction(e -> tryBook());

        HBox buttons = new HBox(10, cancelButton, bookButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        // two equal columns: start and end side by side
        getColumnConstraints().addAll(halfColumn(), halfColumn());

        add(heading, 0, 0, 2, 1);
        add(freeChip, 0, 1, 2, 1);
        add(label("Start"), 0, 2);
        add(label("End"), 1, 2);
        add(startBox, 0, 3);
        add(endBox, 1, 3);
        add(divider, 0, 4, 2, 1);
        add(label("Title"), 0, 5, 2, 1);
        add(titleField, 0, 6, 2, 1);
        add(label("Location"), 0, 7, 2, 1);
        add(locationField, 0, 8, 2, 1);
        add(errorLabel, 0, 9, 2, 1);
        add(buttons, 0, 10, 2, 1);

        setHgap(10);
        setVgap(6);
        GridPane.setMargin(heading, new Insets(0, 0, 4, 0));
        GridPane.setMargin(freeChip, new Insets(0, 0, 4, 0));
        setPadding(new Insets(22, 24, 22, 24));
        setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        // max 440 wide and only as tall as the content
        setPrefWidth(440);
        setMaxWidth(440);
        setMaxHeight(Region.USE_PREF_SIZE);
    }

    // AI-generated (Claude): times every 15 minutes inside the free time.
    // The meeting starts at the beginning of the free time and is one hour long (or
    // shorter if the free time is short).
    // When you pick a new start time, the end time moves to one hour later.
    private void setupTimeBoxes() {
        for (LocalTime time = slotStart; time.isBefore(slotEnd); time = time.plusMinutes(STEP_MINUTES)) {
            startBox.getItems().add(time);
        }
        for (LocalTime time = slotStart.plusMinutes(STEP_MINUTES); time
                .isBefore(slotEnd); time = time.plusMinutes(STEP_MINUTES)) {
            endBox.getItems().add(time);
        }
        endBox.getItems().add(slotEnd);

        startBox.setValue(slotStart);
        endBox.setValue(defaultEnd(slotStart));

        startBox.setOnAction(e -> {
            if (startBox.getValue() != null) {
                endBox.setValue(defaultEnd(startBox.getValue()));
            }
            errorLabel.setText("");
        });
        endBox.setOnAction(e -> errorLabel.setText(""));

        for (ComboBox<LocalTime> box : List.of(startBox, endBox)) {
            box.setMaxWidth(Double.MAX_VALUE);
            box.setVisibleRowCount(8);
            box.setStyle(fieldStyle(FIELD_BORDER));
        }
    }

    // AI-generated (Claude): one hour after the start, but never after the end of
    // the free time
    private LocalTime defaultEnd(LocalTime start) {
        LocalTime end = start.plusMinutes(DEFAULT_MINUTES);
        return end.isAfter(slotEnd) ? slotEnd : end;
    }

    // AI-generated (Claude): checks the times and creates the meeting if everything
    // is ok
    private void tryBook() {
        LocalTime start = startBox.getValue();
        LocalTime end = endBox.getValue();
        if (start == null || end == null) {
            errorLabel.setText("Choose a start and an end time.");
            return;
        }
        if (!end.isAfter(start)) {
            errorLabel.setText("The meeting must end after it starts.");
            return;
        }

        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            title = GROUP_MEETING; // default name if nothing is written
        }

        // several places can be written with a comma between them
        ArrayList<String> locations = new ArrayList<>();
        for (String place : locationField.getText().split(",")) {
            if (!place.trim().isEmpty()) {
                locations.add(place.trim());
            }
        }

        LocalDate date = freeTime.getStart().toLocalDate();
        onBook.accept(new Event(date.atTime(start), date.atTime(end), title, GROUP_MEETING, locations));
    }

    // AI-generated (Claude): empty text field with the light purple style and a
    // dark border when selected
    private TextField textField() {
        TextField field = new TextField();
        field.setStyle(fieldStyle(FIELD_BORDER));
        field.focusedProperty().addListener(
                (obs, wasFocused, isFocused) -> field.setStyle(fieldStyle(isFocused ? TITLE_COLOR : FIELD_BORDER)));
        return field;
    }

    private Label label(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: " + LABEL_COLOR + ";");
        GridPane.setMargin(label, new Insets(6, 0, 0, 0));
        return label;
    }

    private ColumnConstraints halfColumn() {
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(50);
        return column;
    }

    private String fieldStyle(String borderColor) {
        return "-fx-background-color: " + FIELD_COLOR + ";"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-radius: 8; -fx-background-radius: 8;"
                + "-fx-pref-height: 38px; -fx-font-size: 13px;"
                + "-fx-text-fill: #332846;";
    }

    private String buttonStyle(String background, String text) {
        return "-fx-background-color: " + background + "; -fx-text-fill: " + text + ";"
                + "-fx-background-radius: 8; -fx-font-size: 14px;"
                + "-fx-padding: 9 22 9 22; -fx-cursor: hand;";
    }
}