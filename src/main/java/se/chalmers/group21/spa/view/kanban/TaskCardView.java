package se.chalmers.group21.spa.view.kanban;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import se.chalmers.group21.spa.view.enums.DeadlineState;
import se.chalmers.group21.spa.view.kanban.records.TaskCardViewModel;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Displays a single task as a card with the title, an optional description, the deadline with a colour that shows
 * how urgent it is, and the number of assigned users. The card reports a click through a handler, and it can be
 * dragged to move the task to another list. update fills the card with new data. The view only knows its
 * TaskCardViewModel and contains no business logic. All colours and sizes are defined in taskboard.css.
 * @author Thyra Öfverström
 */

public class TaskCardView extends VBox {
    private static final DateTimeFormatter DEADLINE_FORMAT =
            DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private final UUID taskId;
    private Consumer<UUID> onClicked;

    public TaskCardView(TaskCardViewModel viewModel) {
        this.taskId = viewModel.id();
        getStyleClass().add("task-card");
        setSpacing(8);
        setPadding(new Insets(14, 16, 14, 16));
        setCursor(Cursor.HAND);
        setOnMouseClicked(event -> onClicked.accept(taskId));
        setOnDragDetected(event -> {
            Dragboard dragboard = startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.putString(taskId.toString());
            dragboard.setContent(content);
            dragboard.setDragView(snapshot(null, null));   // the card follows the mouse
            event.consume();
        });
        update(viewModel);
    }

    /**
     * Replaces old data with new data and display it for the user
     * @param viewModel
     */
    public void update(TaskCardViewModel viewModel) {
        getChildren().clear();
        getChildren().add(createTitle(viewModel));
        if (hasText(viewModel.description())) {
            getChildren().add(createDescription(viewModel));
        }
        if (hasFooterContent(viewModel)) {
            getChildren().add(createFooter(viewModel));
        }
    }

    /**
     * Sets what happens when a card is clicked
     * @param onClicked
     */
    public void setOnClicked(Consumer<UUID> onClicked) {
        this.onClicked = Objects.requireNonNull(onClicked);
    }

    /**
     * Creates the title of a task
     * @param viewModel
     * @return
     */
    private Label createTitle(TaskCardViewModel viewModel) {
        Label title = new Label(viewModel.title());
        title.getStyleClass().add("task-card-title");
        title.setWrapText(true);
        return title;
    }

    /**
     * Creates the description of a task
     * @param viewModel
     * @return Label
     */
    private Label createDescription(TaskCardViewModel viewModel) {
        Label description = new Label(viewModel.description());
        description.getStyleClass().add("task-card-description");
        description.setWrapText(true);
        description.setMaxHeight(48);
        return description;
    }

    /**
     * Creates the footer of a task where the assignments and deadline are
     * @param viewModel
     * @return HBox
     */
    private HBox createFooter(TaskCardViewModel viewModel) {
        HBox footer = new HBox(8);
        footer.setAlignment(Pos.CENTER_LEFT);

        if (viewModel.deadlineState() != DeadlineState.NONE) {
            footer.getChildren().add(createDeadlineBadge(viewModel));
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        footer.getChildren().add(spacer);

        if (viewModel.assigneeCount() > 0) {
            footer.getChildren().add(createAssigneeLabel(viewModel));
        }
        return footer;
    }

    /**
     * Creates the label for the deadline of a task
     * @param viewModel
     * @return Label
     */
    private Label createDeadlineBadge(TaskCardViewModel viewModel) {
        Label badge = new Label(DEADLINE_FORMAT.format(viewModel.deadline()));
        badge.getStyleClass().addAll("deadline-badge", styleClassFor(viewModel.deadlineState()));
        return badge;
    }

    /**
     * Creates the label for the assignments of a task
     * @param viewModel
     * @return Label
     */
    private Label createAssigneeLabel(TaskCardViewModel viewModel) {
        Label assignees = new Label(viewModel.assigneeCount() + " assigned");
        assignees.getStyleClass().add("task-card-assignees");
        return assignees;
    }

    /**
     * Sets the style class for the deadline states
     * @param state
     * @return
     */
    private String styleClassFor(DeadlineState state) {
        return switch (state) {
            case OVERDUE -> "deadline-overdue";
            case SOON -> "deadline-soon";
            case NORMAL, NONE -> "deadline-normal";
        };
    }

    /**
     * Checks if there are footer content (deadline and assignments)
     * @param viewModel
     * @return boolean
     */
    private boolean hasFooterContent(TaskCardViewModel viewModel) {
        return viewModel.deadlineState() != DeadlineState.NONE || viewModel.assigneeCount() > 0;
    }

    /**
     * Checks if there are any text written, for example a task cannot be saved without a title
     * @param text
     * @return boolean
     */
    private boolean hasText(String text) {
        return text != null && !text.isBlank();
    }
}
