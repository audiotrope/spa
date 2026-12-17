package se.chalmers.group21.spa.view.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.List;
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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.schedule.entites.Event;
/**
 * UserScheduleView shows a user's own schedule for one week (Monday to
 * Friday, 07:00 to 19:00). Each event is shown as an EventView. At the top,
 * the user can browse between weeks, add a new event with AddEventView, or
 * import a schedule with IcsLoaderView. Both open as pop-up windows on top of
 * a darkened background.
 *
 * The first version of this view was written by Fredrik Nilsson in JavaFX,
 * and it was used as a template for GroupScheduleView. It has since been
 * largely rewritten with AI (Claude), and the changes have been reviewed
 * by Fredrik Nilsson, as the course requires.
 *
 * @author Fredrik Nilsson
 */

public class UserScheduleView {

    private String[] days = { "Monday", "Tuesday", "Wednesday", "Thursday", "Friday" };
    private static final int START_HOUR = 7;
    private static final int END_HOUR = 19;
    private static final int HEADER_HEIGHT = 40;
    // AI-generated (Claude): one row in the grid = half an hour, 07–19 gives 24
    // rows
    private static final int SLOT_MINUTES = 30;
    private static final int SLOTS = (END_HOUR - START_HOUR) * 60 / SLOT_MINUTES;
    // AI-generated (Claude): row 0 = top bar, row 1 = day names, row 2 and down =
    // times
    private static final int FIRST_SLOT_ROW = 2;

    // AI-generated (Claude): colors from the group's theme, all in one place
    private static final String BACKGROUND = "white";
    private static final String LINE_COLOR = "#DCE2F2";
    private static final String DAY_COLOR = "#E7ECF8"; // .primary-box
    private static final String TODAY_COLOR = "#C9D4F0"; // a little stronger blue
    private static final String TEXT_DARK = "#332846"; // .label
    private static final String TEXT_GRAY = "#756B85"; // .body-text

    private ArrayList<Event> events;
    private LocalDateTime today = LocalDateTime.now();
    // AI-generated (Claude): the grid, and the Monday of the week that is shown
    private GridPane grid;
    private LocalDate shownMonday = today.toLocalDate().with(DayOfWeek.MONDAY);
    // AI-generated (Claude): root puts the dialogs on top of the grid.
    // onIcsImport and onAddEvent are what should happen when a dialog is done (set
    // by the controller)
    private StackPane root;
    private Consumer<String> onIcsImport = link -> System.out.println("Importing: " + link);
    private Consumer<Event> onAddEvent = event -> System.out.println("New event: " + event.getEventName());

    public UserScheduleView(ArrayList<Event> events) {
        this.events = events;
    }

    // AI-generated (Claude): creates the grid once, then showWeek() draws the
    // content
    public Parent createView() {
        grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(0); // no gaps, so the grid lines are continuous
        grid.setStyle("-fx-background-color: " + BACKGROUND + ";");
        setupColumnsAndRows();
        showWeek();

        // the grid in a StackPane so that the dialogs can be placed on top
        root = new StackPane(grid);
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");
        return root;
    }

    // AI-generated (Claude): lets e.g. ScheduleController decide what happens with
    // the link
    public void setOnIcsImport(Consumer<String> onIcsImport) {
        this.onIcsImport = onIcsImport;
    }

    // AI-generated (Claude): lets e.g. ScheduleController decide what happens with
    // a new event
    public void setOnAddEvent(Consumer<Event> onAddEvent) {
        this.onAddEvent = onAddEvent;
    }

    // AI-generated (Claude): shows a new list of events, e.g. after an event was
    // added
    public void refresh(List<Event> newEvents) {
        this.events = new ArrayList<>(newEvents);
        if (grid != null) {
            showWeek();
        }
    }

    // AI-generated (Claude): clears the grid and draws the week that shownMonday
    // points to.
    // The order matters: things added later are drawn on top, so events are added
    // last.
    private void showWeek() {
        grid.getChildren().clear();
        addTopBar();
        addTimeLabels();

        for (int column = 1; column <= days.length; column++) {
            LocalDate date = shownMonday.plusDays(column - 1);
            addDayHeader(days[column - 1], date, column);
            addDayColumn(column);
        }

        addHourLines();

        for (int column = 1; column <= days.length; column++) {
            LocalDate date = shownMonday.plusDays(column - 1);
            for (Event event : events) {
                if (event.getStart().toLocalDate().equals(date)) {
                    addEvent(event, column);
                }
            }
        }
    }

    // AI-generated (Claude): "< Monday 22, w42 >" to the left, "Add Event" and
    // "Import .ics" to the right
    private void addTopBar() {
        Button previous = new Button("<");
        Button next = new Button(">");
        String arrowStyle = "-fx-font-size: 28px; -fx-background-color: transparent;"
                + "-fx-text-fill: " + TEXT_DARK + "; -fx-padding: 0 10 0 10;";
        previous.setStyle(arrowStyle);
        next.setStyle(arrowStyle);

        Hyperlink dateLink = new Hyperlink(dateText());
        dateLink.setStyle("-fx-font-size: 16px; -fx-text-fill: " + TEXT_GRAY
                + "; -fx-border-color: transparent; -fx-underline: false;");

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

        HBox navigation = new HBox(10, previous, dateLink, next);
        navigation.setAlignment(Pos.CENTER_LEFT);

        // pushes the buttons to the right edge
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button addEventButton = topButton("Add Event");
        addEventButton.setOnAction(e -> openAddEvent());

        Button importButton = topButton("Import .ics");
        importButton.setOnAction(e -> openIcsLoader());

        HBox topBar = new HBox(15, navigation, spacer, addEventButton, importButton);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 0, 50));
        grid.add(topBar, 0, 0, days.length + 1, 1); // spans all columns
    }

    // AI-generated (Claude): white button with a thin border and rounded corners
    private Button topButton(String text) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: white; -fx-border-color: " + LINE_COLOR + ";"
                + "-fx-border-radius: 8; -fx-background-radius: 8;"
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";"
                + "-fx-padding: 10 40 10 40; -fx-cursor: hand;");
        return button;
    }

    // AI-generated (Claude): times in column 0 (07:00–19:00), small and gray
    private void addTimeLabels() {
        for (int hour = START_HOUR; hour <= END_HOUR; hour++) {
            Label time = new Label(String.format("%02d:00", hour));
            time.setStyle("-fx-font-size: 12px; -fx-text-fill: " + TEXT_GRAY + ";");
            if (hour < END_HOUR) {
                grid.add(time, 0, rowFor(hour, 0));
                GridPane.setValignment(time, VPos.TOP);
                time.setTranslateY(-8); // move the text up so it is centered on the line
            } else {
                grid.add(time, 0, FIRST_SLOT_ROW + SLOTS - 1); // 19:00 at the bottom of the last row
                GridPane.setValignment(time, VPos.BOTTOM);
                time.setTranslateY(8);
            }
        }
    }

    // AI-generated (Claude): the day name in a light blue box, today in a stronger
    // blue box
    private void addDayHeader(String day, LocalDate date, int column) {
        Label dayLabel = new Label(day);
        boolean isToday = date.equals(today.toLocalDate());

        String background = isToday ? TODAY_COLOR : DAY_COLOR;
        String textColor = isToday ? TEXT_DARK : TEXT_GRAY;
        dayLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;"
                + "-fx-background-color: " + background + "; -fx-text-fill: " + textColor + ";"
                + "-fx-background-radius: 6;");

        dayLabel.setAlignment(Pos.CENTER);
        dayLabel.setMaxWidth(Double.MAX_VALUE);
        dayLabel.setMinHeight(HEADER_HEIGHT);
        dayLabel.setMaxHeight(HEADER_HEIGHT);
        GridPane.setMargin(dayLabel, new Insets(0, 3, 10, 3)); // small gap between the boxes
        grid.add(dayLabel, column, 1);
    }

    // AI-generated (Claude): white background for one day, with a line on the left
    // (and also on the right for the last day)
    private void addDayColumn(int column) {
        Region dayColumn = new Region();
        String right = (column == days.length) ? "1" : "0";
        dayColumn.setStyle("-fx-background-color: " + BACKGROUND + "; -fx-border-color: " + LINE_COLOR + ";"
                + "-fx-border-width: 0 " + right + " 0 1;");
        grid.add(dayColumn, column, FIRST_SLOT_ROW, 1, SLOTS);
    }

    // AI-generated (Claude): one line across all days at every full hour, from
    // 07:00 to 19:00
    private void addHourLines() {
        Region topLine = new Region();
        topLine.setStyle("-fx-border-color: " + LINE_COLOR + "; -fx-border-width: 1 0 0 0;");
        grid.add(topLine, 1, FIRST_SLOT_ROW, days.length, 1);

        for (int hour = START_HOUR; hour < END_HOUR; hour++) {
            Region hourLine = new Region();
            hourLine.setStyle("-fx-border-color: " + LINE_COLOR + "; -fx-border-width: 0 0 1 0;");
            grid.add(hourLine, 1, rowFor(hour, 0), days.length, 2); // 2 rows = one hour
        }
    }

    // AI-generated (Claude): puts a dark layer with IcsLoaderView on top of the
    // schedule
    private void openIcsLoader() {
        StackPane overlay = darkOverlay();
        IcsLoaderView loader = new IcsLoaderView(
                link -> {
                    onIcsImport.accept(link);
                    root.getChildren().remove(overlay);
                },
                () -> root.getChildren().remove(overlay));
        overlay.getChildren().add(loader);
        root.getChildren().add(overlay);
    }

    // AI-generated (Claude): puts a dark layer with AddEventView on top of the
    // schedule
    private void openAddEvent() {
        StackPane overlay = darkOverlay();
        AddEventView form = new AddEventView(
                event -> {
                    onAddEvent.accept(event);
                    root.getChildren().remove(overlay);
                },
                () -> root.getChildren().remove(overlay));
        overlay.getChildren().add(form);
        root.getChildren().add(overlay);
    }

    // AI-generated (Claude): a dark layer that closes when you click outside the
    // box
    private StackPane darkOverlay() {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");
        overlay.setOnMouseClicked(click -> {
            if (click.getTarget() == overlay) {
                root.getChildren().remove(overlay);
            }
        });
        return overlay;
    }

    // AI-generated (Claude): "Monday 22, w42" if today is in the shown week,
    // otherwise just "w44"
    private String dateText() {
        LocalDate date = today.toLocalDate();
        int week = shownMonday.get(WeekFields.ISO.weekOfWeekBasedYear());

        if (date.isBefore(shownMonday) || date.isAfter(shownMonday.plusDays(6))) {
            return "w" + week; // today is not in the shown week
        }

        String dayName = date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        return dayName + " " + date.getDayOfMonth() + ", w" + week;
    }

    // AI-generated (Claude): column 0 has a fixed width and the days share the rest
    // equally.
    // Row 0 = top bar, row 1 = day names, then one row per half hour sharing the
    // height.
    private void setupColumnsAndRows() {
        grid.getColumnConstraints().add(new ColumnConstraints(50));
        for (int i = 0; i < days.length; i++) {
            ColumnConstraints dayColumn = new ColumnConstraints();
            dayColumn.setHgrow(Priority.ALWAYS);
            dayColumn.setMinWidth(60);
            dayColumn.setPrefWidth(120);
            grid.getColumnConstraints().add(dayColumn);
        }

        grid.getRowConstraints().add(new RowConstraints(70)); // top bar
        grid.getRowConstraints().add(new RowConstraints(HEADER_HEIGHT + 10)); // day names
        for (int i = 0; i < SLOTS; i++) {
            RowConstraints slot = new RowConstraints();
            slot.setVgrow(Priority.ALWAYS);
            slot.setMinHeight(10);
            slot.setPrefHeight(20);
            grid.getRowConstraints().add(slot);
        }
    }

    // AI-generated (Claude): calculates which row a time of day ends up on
    private int rowFor(int hour, int minute) {
        int minutesFromStart = (hour - START_HOUR) * 60 + minute;
        return FIRST_SLOT_ROW + minutesFromStart / SLOT_MINUTES;
    }

    // AI-generated (Claude): puts an event on the right rows in the right column
    private void addEvent(Event event, int column) {
        int startRow = rowFor(event.getStart().getHour(), event.getStart().getMinute());
        int endRow = rowFor(event.getEnd().getHour(), event.getEnd().getMinute());

        if (startRow < FIRST_SLOT_ROW || startRow >= FIRST_SLOT_ROW + SLOTS) {
            return; // the event starts outside 07–19
        }
        int span = Math.max(1, endRow - startRow);
        span = Math.min(span, FIRST_SLOT_ROW + SLOTS - startRow); // cut at 19:00

        EventView eventView = new EventView(event);
        GridPane.setMargin(eventView, new Insets(2, 4, 2, 4));
        grid.add(eventView, column, startRow, 1, span);
    }
}