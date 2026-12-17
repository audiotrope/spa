package se.chalmers.group21.spa.view.kanban;

import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import se.chalmers.group21.spa.view.kanban.records.TaskListViewModel;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Displays one task list as a coloured column with a title, a counter, an add button and the task cards of the
 * list. When the list has no cards a text is shown instead. The column is a drop target for cards, and reports a
 * drop through a handler. The view only receives ready-made TaskCardViews and a TaskListViewModel, so it knows
 * nothing about tasks. The colour is chosen from the position of the list through taskboard.css.
 * @author Thyra Öfverström
 */

public class TaskListView extends VBox {
    private static final int COLOR_COUNT = 4;

    private final Label countLabel = new Label();
    private final Label emptyLabel = new Label("No tasks yet");
    private final VBox cardBox = new VBox(12);
    private final ScrollPane scrollPane = new ScrollPane(cardBox);
    private final Button addButton = new Button("+");
    private static final PseudoClass DROP_TARGET = PseudoClass.getPseudoClass("drop-target");
    private Consumer<UUID> onTaskDropped = id -> { };
    private boolean dropEnabled = false;


    public TaskListView(TaskListViewModel viewModel) {
        getStyleClass().addAll("list-column", "list-color-" + viewModel.position() % COLOR_COUNT);
        setSpacing(16);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        getChildren().addAll(createHeader(viewModel), createAddButton(), createContent());
        enableDropTarget();
    }

    /**
     * Replaces all the cards of a column
     * @param cards
     */
    public void setCards(List<TaskCardView> cards) {
        cardBox.getChildren().setAll(cards);
        updateState();
    }

    /**
     * Update the state of the list
     */
    private void updateState() {
        int count = cardBox.getChildren().size();
        countLabel.setText(String.valueOf(count));
        emptyLabel.setVisible(count == 0);
        scrollPane.setVisible(count > 0);
    }

    /**
     * Sets what happens when add nutton is clicked
     * @param onAddClicked
     */
    public void setOnAddClicked(Runnable onAddClicked) {
        Objects.requireNonNull(onAddClicked);
        addButton.setOnAction(event -> onAddClicked.run());
    }

    /**
     * Creates the header for a list
     * @param viewModel
     * @return HBox
     */
    private HBox createHeader(TaskListViewModel viewModel) {
        Label title = new Label(viewModel.title());
        title.getStyleClass().add("list-title");
        countLabel.getStyleClass().add("list-badge");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, title, spacer, countLabel);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    /**
     * Sets a button visible for the user
     * @param visible
     */
    public void setAddButtonVisible(boolean visible) {
        addButton.setVisible(visible);
        addButton.setManaged(visible);
    }

    /**
     * Creates the add button
     * @return Button
     */
    private Button createAddButton() {
        addButton.getStyleClass().add("add-card");
        addButton.setMaxWidth(Double.MAX_VALUE);
        return addButton;
    }

    /**
     * Creates the area that shows the cards
     * @return StackPane
     */
    private StackPane createContent() {
        cardBox.setPadding(new Insets(4));
        scrollPane.getStyleClass().add("list-scroll");
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        emptyLabel.getStyleClass().add("list-empty");

        StackPane content = new StackPane(scrollPane, emptyLabel);
        VBox.setVgrow(content, Priority.ALWAYS);
        setCards(List.of());
        return content;
    }

    /**
     * Sets what happens when a task is dropped to a list
     * @param onTaskDropped
     */
    public void setOnTaskDropped(Consumer<UUID> onTaskDropped) {
        this.onTaskDropped = Objects.requireNonNull(onTaskDropped);
        this.dropEnabled = true;
    }

    /**
     * Enable the logic in the view that allows the drag-and-drop function
     */
    private void enableDropTarget() {
        setOnDragOver(event -> {
            if (dropEnabled && event.getDragboard().hasString()) {
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });
        setOnDragEntered(event -> {
            if (dropEnabled && event.getDragboard().hasString()) {
                pseudoClassStateChanged(DROP_TARGET, true);   // highlight the column
            }
        });
        setOnDragExited(event -> pseudoClassStateChanged(DROP_TARGET, false));
        setOnDragDropped(event -> {
            Optional<UUID> taskId = readTaskId(event.getDragboard());
            taskId.ifPresent(onTaskDropped);
            event.setDropCompleted(taskId.isPresent());
            event.consume();
        });
    }

    /**
     * Reads the id of a task when dropped
     * @param dragboard
     * @return Optional<UUID>
     */
    private Optional<UUID> readTaskId(Dragboard dragboard) {
        if (!dragboard.hasString()) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(dragboard.getString()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
