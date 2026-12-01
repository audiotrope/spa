package se.chalmers.group21.spa.view.schedule;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import se.chalmers.group21.spa.model.schedule.Event;

// AI-genererad (Claude): ruta för att boka ett möte i en ledig tid
public class BookingView extends GridPane {

    private final Event freeTime;
    private final Consumer<Event> onBook;
    private final ComboBox<LocalTime> startBox = new ComboBox<>();
    private final ComboBox<LocalTime> endBox = new ComboBox<>();
    private final TextField nameField = new TextField();
    private final TextField activityField = new TextField();
    private final TextField locationsField = new TextField();
    private final Label errorLabel = new Label();

    public BookingView(Event freeTime, Consumer<Event> onBook, Runnable onClose) {
        this.freeTime = freeTime;
        this.onBook = onBook;

        Label title = new Label("Boka möte");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button closeButton = new Button("✕");
        closeButton.setStyle("-fx-background-color: transparent; -fx-font-size: 14px;");
        closeButton.setOnAction(e -> onClose.run());

        LocalTime slotStart = freeTime.getStart().toLocalTime();
        LocalTime slotEnd = freeTime.getEnd().toLocalTime();

        // t.ex. "Tisdag 1 december · ledigt 10:30 – 13:00"
        String dateText = freeTime.getStart().format(
                DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.of("sv")));
        dateText = dateText.substring(0, 1).toUpperCase() + dateText.substring(1);
        Label info = new Label(dateText + " · ledigt " + slotStart + " – " + slotEnd);
        info.setWrapText(true);
        info.setStyle("-fx-text-fill: #666666;");

        // valbara tider i steg om 15 minuter inom den lediga tiden
        for (LocalTime t = slotStart; t.isBefore(slotEnd); t = t.plusMinutes(15)) {
            startBox.getItems().add(t);
            endBox.getItems().add(t);
        }
        endBox.getItems().add(slotEnd);

        // standard = den optimala tiden, alltså hela den lediga tiden
        startBox.setValue(slotStart);
        endBox.setValue(slotEnd);
        startBox.setOnAction(e -> errorLabel.setText(""));
        endBox.setOnAction(e -> errorLabel.setText(""));

        HBox timeRow = new HBox(8, new Label("Från"), startBox, new Label("Till"), endBox);
        timeRow.setAlignment(Pos.CENTER_LEFT);

        nameField.setPromptText("Namn på mötet (valfritt)");
        activityField.setPromptText("Aktivitet (valfritt)");
        locationsField.setPromptText("Platser, separerade med komma (valfritt)");

        errorLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px;");

        Button cancelButton = new Button("Avbryt");
        cancelButton.setOnAction(e -> onClose.run());

        Button bookButton = new Button("Boka");
        bookButton.setStyle("-fx-background-color: #4fa9c4; -fx-text-fill: white;");
        bookButton.setOnAction(e -> tryBook());

        HBox buttons = new HBox(8, cancelButton, bookButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        // kolumn 0 tar all bredd, kolumn 1 är bara för krysset
        ColumnConstraints mainColumn = new ColumnConstraints();
        mainColumn.setHgrow(Priority.ALWAYS);
        getColumnConstraints().addAll(mainColumn, new ColumnConstraints());

        add(title, 0, 0);
        add(closeButton, 1, 0);
        add(info, 0, 1, 2, 1);
        add(timeRow, 0, 2, 2, 1);
        add(nameField, 0, 3, 2, 1);
        add(activityField, 0, 4, 2, 1);
        add(locationsField, 0, 5, 2, 1);
        add(errorLabel, 0, 6, 2, 1);
        add(buttons, 0, 7, 2, 1);

        setVgap(10);
        setPadding(new Insets(20, 24, 20, 24));
        setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        // max 440 bred och bara så hög som innehållet, men får krympa i små fönster
        setPrefWidth(440);
        setMaxWidth(440);
        setMaxHeight(Region.USE_PREF_SIZE);
    }

    // kontrollerar tiderna och skapar ett nytt Event om allt ser rätt ut
    private void tryBook() {
        LocalTime start = startBox.getValue();
        LocalTime end = endBox.getValue();
        if (!end.isAfter(start)) {
            errorLabel.setText("Sluttiden måste vara efter starttiden.");
            return;
        }

        LocalDate date = freeTime.getStart().toLocalDate();
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            name = "Gruppmöte"; // standardnamn om inget skrivs
        }
        String activity = activityField.getText().trim();

        ArrayList<String> locations = new ArrayList<>();
        for (String place : locationsField.getText().split(",")) {
            if (!place.trim().isEmpty()) {
                locations.add(place.trim());
            }
        }

        onBook.accept(new Event(date.atTime(start), date.atTime(end), name, activity, locations));
    }
}