package se.chalmers.group21.spa.view.kanban;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import se.chalmers.group21.spa.view.kanban.records.AssigneeOption;
import se.chalmers.group21.spa.view.kanban.records.TaskDetailResult;
import se.chalmers.group21.spa.view.kanban.records.TaskDetailViewModel;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Panel for creating a task or editing an existing one: title, description, deadline and assigned users. It is
 * shown on top of the rest of the application in the same window, so it shares the application's stylesheet. The
 * view contains no business logic. It receives its start values as a TaskDetailViewModel and a list of
 * AssigneeOptions. When the user presses Save, the input is handed to a handler as a TaskDetailResult. The handler
 * returns an error message if the model rejects the input, and the panel then stays open and shows the message.
 * The panel is a StackPane so that it can cover and be centered on top of the existing content. Inside it a VBox
 * holds the form, and a HBox holds the buttons at the bottom.
 * @author Thyra Öfverström
 */

public class TaskDetailView extends StackPane {
    private final TextField titleField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final DatePicker deadlinePicker = new DatePicker();
    private final Map<UUID, CheckBox> assigneeBoxes = new LinkedHashMap<>();
    private final Label errorLabel = new Label();
    private final Button deleteButton = new Button("Delete");
    private Supplier<Optional<String>> onDelete = Optional::empty;
    private boolean confirmingDelete = false;
    private StackPane host;
    private Function<TaskDetailResult, Optional<String>> onSave = result -> Optional.empty();

    public TaskDetailView(String headingText, TaskDetailViewModel viewModel, List<AssigneeOption> assigneeOptions) {
        getStyleClass().add("overlay-backdrop");
        setAlignment(Pos.CENTER);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setOnMouseClicked(event -> {
            if (event.getTarget() == this) {
                close();
            }
        });

        titleField.setText(viewModel.title());
        descriptionArea.setText(viewModel.description());
        descriptionArea.setPrefRowCount(4);
        descriptionArea.setWrapText(true);
        deadlinePicker.setValue(viewModel.deadline());
        deadlinePicker.setMaxWidth(Double.MAX_VALUE);
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        getChildren().add(createPanel(headingText, assigneeOptions));
    }

    /**
     * Sets what happens when user press of the save button
     * @param onSave
     */
    public void setOnSave(Function<TaskDetailResult, Optional<String>> onSave) {
        this.onSave = Objects.requireNonNull(onSave);
    }

    /**
     * Shows the panel of top of the content window
     * @param host
     */
    public void showIn(StackPane host) {
        this.host = host;
        host.getChildren().add(this);
        Platform.runLater(titleField::requestFocus);
    }

    /**
     * Close the pop-up window
     */
    public void close() {
        if (host != null) {
            host.getChildren().remove(this);
        }
    }

    /**
     * Creates the panel with heading, fields and buttons
     * @param headingText
     * @param assigneeOptions
     * @return VBox
     */
    private VBox createPanel(String headingText, List<AssigneeOption> assigneeOptions) {
        Label heading = new Label(headingText);
        heading.getStyleClass().add("detail-heading");

        VBox panel = new VBox(14);
        panel.getStyleClass().add("detail-panel");
        panel.setMaxWidth(420);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        panel.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                close();
            }
        });

        panel.getChildren().addAll(
                heading,
                labeled("Title", titleField),
                labeled("Description", descriptionArea),
                labeled("Deadline", deadlinePicker));
        if (!assigneeOptions.isEmpty()) {
            panel.getChildren().add(labeled("Assigned", createAssigneeList(assigneeOptions)));
        }
        panel.getChildren().addAll(errorLabel, createButtons());
        return panel;
    }

    /**
     * Puts a small label above a field
     * @param text
     * @param field
     * @return VBox
     */
    private VBox labeled(String text, Node field) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return new VBox(4, label, field);
    }

    /**
     * Creates a checkbox for each user, selected for the users that are assigned
     * @param options
     * @return VBox
     */
    private VBox createAssigneeList(List<AssigneeOption> options) {
        VBox box = new VBox(6);
        for (AssigneeOption option : options) {
            CheckBox checkBox = new CheckBox(option.name());
            checkBox.setSelected(option.selected());
            assigneeBoxes.put(option.id(), checkBox);
            box.getChildren().add(checkBox);
        }
        return box;
    }

    /**
     * Creates all the buttons for the panel
     * @return
     */
    private HBox createButtons() {
        deleteButton.getStyleClass().add("button-danger");
        deleteButton.setVisible(false);
        deleteButton.setManaged(false);
        deleteButton.setOnAction(event -> delete());

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("button-secondary");
        cancel.setOnAction(event -> close());

        Button save = new Button("Save");
        save.getStyleClass().add("button-primary");
        save.setOnAction(event -> save());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttons = new HBox(10, deleteButton, spacer, cancel, save);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        return buttons;
    }

    /**
     * Hands the input to the save handler and closes the panel or shows the error message
     */
    private void save() {
        Optional<String> error = onSave.apply(readInput());
        if (error.isPresent()) {
            errorLabel.setText(error.get());
        } else {
            close();
        }
    }

    /**
     * Sets what happens when a user presses delete button
     * @param onDelete
     */
    public void setOnDelete(Supplier<Optional<String>> onDelete) {
        this.onDelete = Objects.requireNonNull(onDelete);
        deleteButton.setVisible(true);
        deleteButton.setManaged(true);
    }

    /**
     * Asks for a second click to confirm. After the second click the delete handler is called, and the panel is closed or shows the error
     */
    private void delete() {
        if (!confirmingDelete) {
            confirmingDelete = true;
            deleteButton.setText("Click again to delete");
            deleteButton.getStyleClass().add("button-danger-confirm");
            return;
        }
        Optional<String> error = onDelete.get();
        if (error.isPresent()) {
            errorLabel.setText(error.get());
        } else {
            close();
        }
    }

    /**
     * Collects what the user has input into a TaskDetailResult
     * @return TaskDetailResult
     */
    private TaskDetailResult readInput() {
        Set<UUID> selected = new HashSet<>();
        assigneeBoxes.forEach((id, box) -> {
            if (box.isSelected()) {
                selected.add(id);
            }
        });
        return new TaskDetailResult(titleField.getText(), descriptionArea.getText(),
                deadlinePicker.getValue(), selected);
    }
}