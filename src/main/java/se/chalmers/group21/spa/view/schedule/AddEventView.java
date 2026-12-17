package se.chalmers.group21.spa.view.schedule;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import se.chalmers.group21.spa.model.schedule.entites.Event;
/**
 * AddEventView is a pop-up window where the user can add a new event to
 * their own schedule. The user chooses a date, a start time and an end time
 * (07:00 to 19:00, in 15-minute steps) and enters a title. Location and
 * activity are optional. If something is missing or wrong, an error message
 * is shown. When the user clicks "Save", the event is sent back through a
 * callback, so the view does not change the model itself.
 *
 * This JavaFX class has been fully generated with AI (Claude) and has been
 * reviewed by Fredrik Nilsson, as the course requires.
 *
 * @author Fredrik Nilsson
 */

// AI-generated
public class AddEventView extends GridPane {

    // AI-generated (Claude): same colors as IcsLoaderView
    private static final String TITLE_COLOR = "#1E3A5F";
    private static final String LABEL_COLOR = "#4A5A72";
    private static final String FIELD_COLOR = "#F4F1FB";
    private static final String FIELD_BORDER = "#D9D2EE";
    private static final String CANCEL_COLOR = "#ECE8F7";
    private static final String ERROR_COLOR = "#C0392B";

    // AI-generated (Claude): the times in the dropdowns, same hours as the
    // schedule, every 15 minutes
    private static final LocalTime FIRST_TIME = LocalTime.of(7, 0);
    private static final LocalTime LAST_TIME = LocalTime.of(19, 0);
    private static final int STEP_MINUTES = 15;

    private final DatePicker datePicker = new DatePicker(LocalDate.now()); // always starts on today
    private final ComboBox<LocalTime> startBox = new ComboBox<>();
    private final ComboBox<LocalTime> endBox = new ComboBox<>();
    private final TextField titleField = textField();
    private final TextField locationField = textField();
    private final TextField activityField = textField();
    private final Label errorLabel = new Label();
    private final Consumer<Event> onSave;

    public AddEventView(Consumer<Event> onSave, Runnable onClose) {
        this.onSave = onSave;

        Label heading = new Label("New event");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TITLE_COLOR + ";");

        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setStyle(fieldStyle(FIELD_BORDER));
        datePicker.getEditor().setStyle("-fx-background-color: transparent; -fx-font-size: 13px;");

        setupTimeBoxes();

        errorLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + ERROR_COLOR + ";");

        // a thin line between the time row and the rest
        Region divider = new Region();
        divider.setStyle("-fx-border-color: " + FIELD_BORDER + "; -fx-border-width: 1 0 0 0;");
        divider.setMinHeight(1);
        GridPane.setMargin(divider, new Insets(14, 0, 4, 0));

        // Location and Activity side by side
        HBox locationAndActivity = new HBox(10,
                labeled("Location", locationField),
                labeled("Activity", activityField));

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle(buttonStyle(CANCEL_COLOR, TITLE_COLOR));
        cancelButton.setOnAction(e -> onClose.run());

        Button saveButton = new Button("Save");
        saveButton.setStyle(buttonStyle(TITLE_COLOR, "white"));
        saveButton.setOnAction(e -> trySave());

        HBox buttons = new HBox(10, cancelButton, saveButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        // three columns for the first row: the date gets a little more space
        getColumnConstraints().addAll(percentColumn(40), percentColumn(30), percentColumn(30));

        add(heading, 0, 0, 3, 1);
        add(label("Date"), 0, 1);
        add(label("Start"), 1, 1);
        add(label("End"), 2, 1);
        add(datePicker, 0, 2);
        add(startBox, 1, 2);
        add(endBox, 2, 2);
        add(divider, 0, 3, 3, 1);
        add(label("Title"), 0, 4, 3, 1);
        add(titleField, 0, 5, 3, 1);
        add(locationAndActivity, 0, 6, 3, 1);
        add(errorLabel, 0, 7, 3, 1);
        add(buttons, 0, 8, 3, 1);

        setHgap(10);
        setVgap(6);
        GridPane.setMargin(heading, new Insets(0, 0, 8, 0));
        setPadding(new Insets(22, 24, 22, 24));
        setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        // max 440 wide and only as tall as the content
        setPrefWidth(440);
        setMaxWidth(440);
        setMaxHeight(Region.USE_PREF_SIZE);
    }

    // AI-generated (Claude): fills both dropdowns with 07:00, 07:15 ... 19:00.
    // When you pick a start time, the end time is set to one hour later.
    private void setupTimeBoxes() {
        for (LocalTime time = FIRST_TIME; !time.isAfter(LAST_TIME); time = time.plusMinutes(STEP_MINUTES)) {
            startBox.getItems().add(time);
            endBox.getItems().add(time);
        }

        startBox.setValue(LocalTime.of(8, 0));
        endBox.setValue(LocalTime.of(9, 0));

        startBox.setOnAction(e -> {
            LocalTime start = startBox.getValue();
            if (start != null) {
                LocalTime end = start.plusHours(1);
                endBox.setValue(end.isAfter(LAST_TIME) ? LAST_TIME : end);
            }
            errorLabel.setText("");
        });
        endBox.setOnAction(e -> errorLabel.setText(""));

        for (ComboBox<LocalTime> box : java.util.List.of(startBox, endBox)) {
            box.setMaxWidth(Double.MAX_VALUE);
            box.setVisibleRowCount(8);
            box.setStyle(fieldStyle(FIELD_BORDER));
        }
    }

    // AI-generated (Claude): checks the fields and creates the event if everything
    // is ok
    private void trySave() {
        String title = titleField.getText().trim();
        LocalDate date = datePicker.getValue();
        LocalTime start = startBox.getValue();
        LocalTime end = endBox.getValue();

        if (date == null) {
            errorLabel.setText("Choose a date.");
            return;
        }
        if (start == null || end == null) {
            errorLabel.setText("Choose a start and an end time.");
            return;
        }
        if (!end.isAfter(start)) {
            errorLabel.setText("The event must end after it starts.");
            return;
        }
        if (title.isEmpty()) {
            errorLabel.setText("Enter a title.");
            return;
        }

        ArrayList<String> locations = new ArrayList<>();
        String location = locationField.getText().trim();
        if (!location.isEmpty()) {
            locations.add(location);
        }

        String activity = activityField.getText().trim();
        Event event = new Event(LocalDateTime.of(date, start), LocalDateTime.of(date, end),
                title, activity.isEmpty() ? null : activity, locations);
        onSave.accept(event);
    }

    // AI-generated (Claude): empty text field with the light purple style and a
    // dark border when selected
    private TextField textField() {
        TextField field = new TextField();
        field.setStyle(fieldStyle(FIELD_BORDER));
        field.focusedProperty().addListener(
                (obs, wasFocused, isFocused) -> field.setStyle(fieldStyle(isFocused ? TITLE_COLOR : FIELD_BORDER)));
        // remove the error message as soon as you change something
        field.textProperty().addListener((obs, oldText, newText) -> errorLabel.setText(""));
        return field;
    }

    // AI-generated (Claude): a label above a field, taking half of the row
    private VBox labeled(String text, TextField field) {
        VBox box = new VBox(6, label(text), field);
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private Label label(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: " + LABEL_COLOR + ";");
        GridPane.setMargin(label, new Insets(6, 0, 0, 0));
        return label;
    }

    private ColumnConstraints percentColumn(double percent) {
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(percent);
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