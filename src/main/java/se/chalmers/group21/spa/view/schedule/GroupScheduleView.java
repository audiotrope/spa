package se.chalmers.group21.spa.view.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;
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
import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
/**
 * GroupScheduleView shows a group's schedule for one week (Monday to Friday,
 * 07:00 to 19:00). Free time slots are shown as buttons that open a
 * BookingView, and booked meetings are shown as EventViews. At the top, the
 * user can browse between weeks and see a suggestion for the next best
 * meeting time, which can be booked directly with "Yes".
 *
 * This JavaFX class has almost entirely been generated with AI (Claude),
 * based on input from our Figma designs. It has been reviewed by
 * Fredrik Nilsson, as the course requires.
 *
 * @author Fredrik Nilsson
 */

// AI-generated
public class GroupScheduleView {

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
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    // AI-generated (Claude): must match the activity that EventView uses to show a
    // group meeting
    private static final String GROUP_MEETING = "Group meeting";

    // AI-generated (Claude): colors from the group's theme, same as
    // UserScheduleView
    private static final String BACKGROUND = "white";
    private static final String LINE_COLOR = "#DCE2F2";
    private static final String DAY_COLOR = "#E7ECF8";
    private static final String TODAY_COLOR = "#C9D4F0";
    private static final String TEXT_DARK = "#332846";
    private static final String TEXT_GRAY = "#756B85";
    // AI-generated (Claude): light peach = possible meeting, the stronger peach is
    // used by EventView for booked ones
    private static final String FREE_COLOR = "#FDF6F0";
    private static final String FREE_BORDER = "#E3C4A8";
    private static final String FREE_TEXT = "#8A6A50";
    private static final String NO_COLOR = "#F1EFF5";

    private GroupSchedule groupSchedule;
    private ArrayList<Event> freeTimes;
    private ArrayList<Event> bookedMeetings;
    private LocalDateTime today = LocalDateTime.now();
    private GridPane grid;
    private LocalDate shownMonday = today.toLocalDate().with(DayOfWeek.MONDAY);
    private StackPane root;
    private StackPane overlay;
    // AI-generated (Claude): becomes true when the user clicks "No" on the
    // suggestion
    private boolean suggestionDismissed = false;

    // AI-generated (Claude): what happens when a meeting is booked. For now: add it
    // to the group's
    // schedule and redraw. Should be set by ScheduleController later (e.g. to save
    // it).
    private Consumer<Event> onBook = booked -> {
        groupSchedule.addEvent(booked);
        refresh();
    };

    public GroupScheduleView(GroupSchedule groupSchedule) {
        this.groupSchedule = groupSchedule;
        this.freeTimes = groupSchedule.getMetingTimes();
        this.bookedMeetings = groupSchedule.getSchedule();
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

        // the grid in a StackPane so that the booking box can be placed on top
        root = new StackPane(grid);
        root.setStyle("-fx-background-color: " + BACKGROUND + ";");
        return root;
    }

    // AI-generated (Claude): lets ScheduleController decide what happens when a
    // meeting is booked
    public void setOnBook(Consumer<Event> onBook) {
        this.onBook = onBook;
    }

    // AI-generated (Claude): gets the free times and booked meetings again and
    // redraws (e.g. after a booking)
    public void refresh() {
        freeTimes = groupSchedule.getMetingTimes();
        bookedMeetings = groupSchedule.getSchedule();
        if (grid != null) {
            showWeek();
        }
    }

    // AI-generated (Claude): shows a new copy of the group's schedule, e.g. after a
    // booking was saved
    public void refresh(GroupSchedule newSchedule) {
        this.groupSchedule = newSchedule;
        refresh();
    }

    // AI-generated (Claude): clears the grid and draws the week that shownMonday
    // points to.
    // The order matters: things added later are drawn on top, so the meetings are
    // added last.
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
            for (Event free : freeTimes) {
                if (free.getStart().toLocalDate().equals(date)) {
                    addFreeTime(free, column);
                }
            }
            for (Event booked : bookedMeetings) {
                if (booked.getStart().toLocalDate().equals(date)) {
                    addBookedMeeting(booked, column);
                }
            }
        }
    }

    // AI-generated (Claude): "< Monday 22, w42 >" to the left, then the suggested
    // meeting with Yes and No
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

        HBox topBar = new HBox(40, navigation);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(0, 0, 0, 50));

        Optional<Event> suggestion = suggestedMeeting();
        if (suggestion.isPresent() && !suggestionDismissed) {
            topBar.getChildren().add(suggestionBox(suggestion.get()));
        }

        grid.add(topBar, 0, 0, days.length + 1, 1); // spans all columns
    }

    // AI-generated (Claude): "Next best meeting time is on Monday 07:00 – 08:00?"
    // with Yes and No
    private HBox suggestionBox(Event meeting) {
        String day = meeting.getStart().format(DateTimeFormatter.ofPattern("EEEE d MMM", Locale.ENGLISH));
        Label text = new Label("Next best meeting time is on\n" + day + " "
                + meeting.getStart().format(TIME_FORMAT) + " – " + meeting.getEnd().format(TIME_FORMAT) + "?");
        text.setStyle("-fx-font-size: 15px; -fx-text-fill: " + TEXT_DARK + ";");

        Button yes = suggestionButton("Yes", TODAY_COLOR);
        yes.setOnAction(e -> onBook.accept(meeting)); // book it directly

        Button no = suggestionButton("No", NO_COLOR);
        no.setOnAction(e -> {
            suggestionDismissed = true; // the text and the buttons disappear
            showWeek();
        });

        HBox box = new HBox(15, text, yes, no);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private Button suggestionButton(String text, String background) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + background + "; -fx-background-radius: 8;"
                + "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";"
                + "-fx-padding: 10 26 10 26; -fx-cursor: hand;");
        return button;
    }

    // AI-generated (Claude): the next free time, starting at the earliest now
    // (rounded up to a quarter)
    // and at most SUGGESTED_MINUTES long
    private Optional<Event> suggestedMeeting() {
        Optional<Event> next = groupSchedule.getNextPossibleMeeting();
        if (next.isEmpty()) {
            return Optional.empty();
        }
        Event free = next.get();

        LocalDateTime start = free.getStart();
        LocalDateTime now = LocalDateTime.now();
        if (start.isBefore(now)) {
            start = roundUpToQuarter(now);
        }
        LocalDateTime end = free.getEnd();
        // the whole free time
        if (!end.isAfter(start)) {
            return Optional.empty();
        }
        return Optional.of(new Event(start, end, GROUP_MEETING, GROUP_MEETING, new ArrayList<>()));
    }

    // AI-generated (Claude): e.g. 13:07 becomes 13:15
    private LocalDateTime roundUpToQuarter(LocalDateTime time) {
        LocalDateTime rounded = time.withSecond(0).withNano(0);
        int rest = rounded.getMinute() % 15;
        return rest == 0 ? rounded : rounded.plusMinutes(15 - rest);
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

    // AI-generated (Claude): the first row and how many rows a time span covers, or
    // null if outside 07–19
    private int[] rowsFor(Event event) {
        int startRow = rowFor(event.getStart().getHour(), event.getStart().getMinute());
        int endRow = rowFor(event.getEnd().getHour(), event.getEnd().getMinute());
        if (startRow < FIRST_SLOT_ROW || startRow >= FIRST_SLOT_ROW + SLOTS) {
            return null; // starts outside 07–19
        }
        int span = Math.max(1, endRow - startRow);
        span = Math.min(span, FIRST_SLOT_ROW + SLOTS - startRow); // cut at 19:00
        return new int[] { startRow, span };
    }

    // AI-generated (Claude): a free time as a light peach button with a dashed
    // border
    private void addFreeTime(Event freeTime, int column) {
        int[] rows = rowsFor(freeTime);
        if (rows == null) {
            return;
        }

        Button button = new Button("Free\n"
                + freeTime.getStart().format(TIME_FORMAT) + " – " + freeTime.getEnd().format(TIME_FORMAT));
        button.setAlignment(Pos.TOP_LEFT);
        button.setMinSize(0, 0);
        button.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE); // fill the cell
        button.setStyle("-fx-background-color: " + FREE_COLOR + "; -fx-border-color: " + FREE_BORDER + ";"
                + "-fx-border-style: dashed; -fx-border-radius: 6; -fx-background-radius: 6;"
                + "-fx-text-fill: " + FREE_TEXT + "; -fx-font-size: 12px; -fx-cursor: hand;");
        button.setOnAction(e -> openBooking(freeTime));

        GridPane.setMargin(button, new Insets(2, 4, 2, 4));
        grid.add(button, column, rows[0], 1, rows[1]);
    }

    // AI-generated (Claude): a booked meeting, drawn by EventView in the stronger
    // peach color
    private void addBookedMeeting(Event meeting, int column) {
        int[] rows = rowsFor(meeting);
        if (rows == null) {
            return;
        }
        EventView eventView = new EventView(meeting);
        GridPane.setMargin(eventView, new Insets(2, 4, 2, 4));
        grid.add(eventView, column, rows[0], 1, rows[1]);
    }

    // AI-generated (Claude): opens BookingView on top of the schedule
    private void openBooking(Event freeTime) {
        BookingView booking = new BookingView(freeTime,
                booked -> {
                    closeOverlay();
                    onBook.accept(booked);
                },
                () -> closeOverlay());
        showOverlay(booking);
    }

    // AI-generated (Claude): puts a dark layer with a box on top of the schedule
    private void showOverlay(Region content) {
        overlay = new StackPane(content);
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");
        overlay.setOnMouseClicked(click -> {
            if (click.getTarget() == overlay) {
                closeOverlay(); // a click on the dark area closes it
            }
        });
        root.getChildren().add(overlay);
    }

    // AI-generated (Claude): removes the dark layer
    private void closeOverlay() {
        root.getChildren().remove(overlay);
        overlay = null;
    }

}