package se.chalmers.group21.spa.view.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.schedule.Event;
import se.chalmers.group21.spa.model.schedule.GroupSchedule;

// AI-genererad (Claude): visar gruppens lediga mötestider (från getMetingTimes).
// Byggd som UserScheduleview, men varje tid är en knapp som öppnar BookingView.
public class GroupScheduleView {

    private String[] days = { "Måndag", "Tisdag", "Onsdag", "Torsdag", "Fredag" };
    private static final int START_HOUR = 7;
    private static final int END_HOUR = 19;
    private static final int HEADER_HEIGHT = 50;
    // AI-genererad (Claude): en rad i rutnätet = en halvtimme, 07–19 ger 24 rader
    private static final int SLOT_MINUTES = 30;
    private static final int SLOTS = (END_HOUR - START_HOUR) * 60 / SLOT_MINUTES;
    // AI-genererad (Claude): rad 0 = veckobläddring, rad 1 = dagnamn, rad 2 och
    // neråt = tider
    private static final int FIRST_SLOT_ROW = 2;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    // AI-genererad (Claude): gruppens schema, och de lediga tiderna som visas
    private GroupSchedule groupSchedule;
    private ArrayList<Event> events;
    private LocalDateTime today = LocalDateTime.now();
    private GridPane grid;
    private LocalDate shownMonday = today.toLocalDate().with(DayOfWeek.MONDAY);
    private StackPane root;
    private StackPane overlay;

    // AI-genererad (Claude): vad som händer när man bokar. Tillfälligt: lägg till i
    // gruppens
    // schema och rita om. Ska flyttas till ScheduleController senare (t.ex. spara i
    // databasen).
    private Consumer<Event> onBook = booked -> {
        groupSchedule.addEvent(booked);
        refresh();
    };

    // AI-genererad (Claude): bara lediga tider visas, inga användar-events
    public GroupScheduleView(GroupSchedule groupSchedule) {
        this.groupSchedule = groupSchedule;
        this.events = groupSchedule.getMetingTimes();
    }

    // AI-genererad (Claude): skapar rutnätet en gång, sedan ritas innehållet av
    // showWeek()
    public Parent createView() {
        grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        setupColumnsAndRows();
        showWeek();

        // rutnätet i en StackPane så att bokningsrutan kan ligga ovanpå
        root = new StackPane(grid);
        return root;
    }

    // AI-genererad (Claude): låter ScheduleController bestämma vad som händer vid
    // bokning
    public void setOnBook(Consumer<Event> onBook) {
        this.onBook = onBook;
    }

    // AI-genererad (Claude): hämtar lediga tider på nytt och ritar om (t.ex. efter
    // en bokning)
    public void refresh() {
        events = groupSchedule.getMetingTimes();
        if (grid != null) {
            showWeek();
        }
    }

    // AI-genererad (Claude): tömmer rutnätet och ritar upp veckan som shownMonday
    // pekar på
    private void showWeek() {
        grid.getChildren().clear();
        addWeekNavigation();

        // AI-genererad (Claude): tider i kolumn 0 (07:00–19:00)
        for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
            Label time = new Label(String.format("%02d:00", hour));
            if (hour < END_HOUR) {
                grid.add(time, 0, rowFor(hour, 0));
                GridPane.setValignment(time, VPos.TOP);
                time.setTranslateY(-8); // flytta upp texten så att den hamnar mitt på linjen
            } else {
                grid.add(time, 0, FIRST_SLOT_ROW + SLOTS - 1); // 19:00 längst ner på sista raden
                GridPane.setValignment(time, VPos.BOTTOM);
                time.setTranslateY(8);
            }
        }

        int column = 1; // AI-genererad (Claude): kolumn 0 är tiderna, dagarna börjar på 1
        for (String day : days) {
            // AI-genererad (Claude): datumet för den här kolumnen
            LocalDate date = shownMonday.plusDays(column - 1);
            Label dayLabel = new Label(day);

            // AI-genererad (Claude): jämför hela datumet, så att bara idag blir fet
            if (date.equals(today.toLocalDate())) {

                dayLabel.setStyle(
                        "-fx-font-size: 20px; -fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 10; -fx-font-weight: bold;");
            } else {
                dayLabel.setStyle(
                        "-fx-font-size: 20px; -fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 10;");
            }

            dayLabel.setAlignment(Pos.CENTER);
            // AI-genererad (Claude): fyll kolumnens bredd, och luft under
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setMinHeight(HEADER_HEIGHT);
            dayLabel.setMaxHeight(HEADER_HEIGHT);
            GridPane.setMargin(dayLabel, new Insets(0, 0, 10, 0));
            grid.add(dayLabel, column, 1);

            Pane dayBox = new Pane();
            dayBox.setStyle(
                    "-fx-background-color: white; -fx-border-color: #aaaaaa; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
            // AI-genererad (Claude): rutan sträcker sig över alla tidsrader
            grid.add(dayBox, column, FIRST_SLOT_ROW, 1, SLOTS);

            // AI-genererad (Claude): en tunn linje vid varje heltimme
            for (int hour = START_HOUR; hour < END_HOUR - 1; hour++) {
                Region hourLine = new Region();
                hourLine.setStyle("-fx-border-color: transparent transparent #e0e6ea transparent;");
                grid.add(hourLine, column, rowFor(hour, 0), 1, 2);
            }

            // AI-genererad (Claude): bara lediga tider som är på exakt det här datumet
            for (Event event : events) {
                if (event.getStart().toLocalDate().equals(date)) {
                    addFreeTime(event, column);
                }
            }

            column++;
        }
    }

    // AI-genererad (Claude): "< Tisdag 1, V49 >" överst. Ingen importknapp i
    // gruppvyn.
    private void addWeekNavigation() {
        Button previous = new Button("<");
        Button next = new Button(">");
        previous.setStyle("-fx-font-size: 24px; -fx-background-color: transparent;");
        next.setStyle("-fx-font-size: 24px; -fx-background-color: transparent;");

        Hyperlink dateLink = new Hyperlink(dateText());
        dateLink.setStyle("-fx-font-size: 18px; -fx-text-fill: black;");

        previous.setOnAction(e -> {
            shownMonday = shownMonday.minusWeeks(1);
            showWeek();
        });
        next.setOnAction(e -> {
            shownMonday = shownMonday.plusWeeks(1);
            showWeek();
        });
        dateLink.setOnAction(e -> {
            shownMonday = today.toLocalDate().with(DayOfWeek.MONDAY);
            showWeek();
        });

        HBox navigation = new HBox(30, previous, dateLink, next);
        navigation.setAlignment(Pos.CENTER);
        grid.add(navigation, 0, 0, days.length + 1, 1); // sträcker sig över alla kolumner
    }

    // AI-genererad (Claude): "Tisdag 1, V49" om idag finns i veckan, annars bara
    // "V51"
    private String dateText() {
        LocalDate date = today.toLocalDate();
        int week = shownMonday.get(WeekFields.ISO.weekOfWeekBasedYear());

        if (date.isBefore(shownMonday) || date.isAfter(shownMonday.plusDays(6))) {
            return "V" + week; // idag finns inte i veckan som visas
        }

        String dayName = date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.of("sv"));
        dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1); // stor första bokstav
        return dayName + " " + date.getDayOfMonth() + ", V" + week;
    }

    // AI-genererad (Claude): kolumn 0 har fast bredd och dagarna delar lika på
    // resten.
    // Rad 0 = bläddring, rad 1 = dagnamn, sedan en rad per halvtimme som delar lika
    // på höjden.
    private void setupColumnsAndRows() {
        grid.getColumnConstraints().add(new ColumnConstraints(50));
        for (int i = 0; i < days.length; i++) {
            ColumnConstraints dayColumn = new ColumnConstraints();
            dayColumn.setHgrow(Priority.ALWAYS);
            dayColumn.setMinWidth(60);
            dayColumn.setPrefWidth(120);
            grid.getColumnConstraints().add(dayColumn);
        }

        grid.getRowConstraints().add(new RowConstraints(50)); // bläddring
        grid.getRowConstraints().add(new RowConstraints(HEADER_HEIGHT + 10)); // dagnamn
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
        return FIRST_SLOT_ROW + minutesFromStart / SLOT_MINUTES;
    }

    // AI-genererad (Claude): lägger en ledig tid som knapp på rätt rader i rätt
    // kolumn
    private void addFreeTime(Event freeTime, int column) {
        int startRow = rowFor(freeTime.getStart().getHour(), freeTime.getStart().getMinute());
        int endRow = rowFor(freeTime.getEnd().getHour(), freeTime.getEnd().getMinute());

        if (startRow < FIRST_SLOT_ROW || startRow >= FIRST_SLOT_ROW + SLOTS) {
            return; // börjar utanför 07–19
        }
        int span = Math.max(1, endRow - startRow);
        span = Math.min(span, FIRST_SLOT_ROW + SLOTS - startRow); // klipp vid 19:00

        Button button = new Button("Ledig\n"
                + freeTime.getStart().format(TIME_FORMAT) + " – " + freeTime.getEnd().format(TIME_FORMAT));
        button.setAlignment(Pos.TOP_LEFT);
        button.setMinSize(0, 0);
        button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); // fyll cellen
        button.setStyle("-fx-background-color: #d6f5df; -fx-border-color: #20e35e; -fx-border-style: dashed;"
                + "-fx-border-radius: 12; -fx-background-radius: 12; -fx-cursor: hand;");
        button.setOnAction(e -> openBooking(freeTime));

        GridPane.setMargin(button, new Insets(2, 4, 2, 4));
        grid.add(button, column, startRow, 1, span);
    }

    // AI-genererad (Claude): öppnar BookingView ovanpå schemat
    private void openBooking(Event freeTime) {
        BookingView booking = new BookingView(freeTime,
                booked -> {
                    closeOverlay();
                    onBook.accept(booked);
                },
                () -> closeOverlay());
        showOverlay(booking);
    }

    // AI-genererad (Claude): lägger ett mörkt lager med en ruta ovanpå schemat
    private void showOverlay(Region content) {
        overlay = new StackPane(content);
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");
        overlay.setOnMouseClicked(click -> {
            if (click.getTarget() == overlay) {
                closeOverlay(); // klick på det mörka stänger
            }
        });
        root.getChildren().add(overlay);
    }

    // AI-genererad (Claude): tar bort det mörka lagret
    private void closeOverlay() {
        root.getChildren().remove(overlay);
        overlay = null;
    }
}