package se.chalmers.group21.spa.view;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import se.chalmers.group21.spa.view.kanban.AssigneeOption;
import se.chalmers.group21.spa.view.kanban.TaskDetailViewModel;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @author Thyra Öfverström
 */

public class AddMemberDetailView extends StackPane {
    private final Map<UUID, CheckBox> assigneeBoxes = new LinkedHashMap<>();
    private final Label errorLabel = new Label();
    private final Button deleteButton = new Button("Delete");
    private Supplier<Optional<String>> onDelete = Optional::empty;
    private boolean confirmingDelete = false;
    private StackPane host;

    public AddMemberDetailView(String headingText, AddMemberDetailViewModel viewModel, List<AssigneeOption> assigneeOptions) {
        getStyleClass().add("overlay-backdrop");
        setAlignment(Pos.CENTER);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setOnMouseClicked(event -> {
            if (event.getTarget() == this) {
                close();
            }
        });
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        getChildren().add(createPanel(headingText, assigneeOptions));
    }

    /*public void setOnSave(Function<Optional<String>> onSave) {
        this.onSave = Objects.requireNonNull(onSave);
    }*/

    public void showIn(StackPane host) {
        this.host = host;
        host.getChildren().add(this);
    }

    public void close() {
        if (host != null) {
            host.getChildren().remove(this);
        }
    }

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
                heading);
        if (!assigneeOptions.isEmpty()) {
            panel.getChildren().add(labeled("Assigned", createAssigneeList(assigneeOptions)));
        }
        panel.getChildren().addAll(errorLabel, createButtons());
        return panel;
    }

    private VBox labeled(String text, Node field) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return new VBox(4, label, field);
    }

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
        //save.setOnAction(event -> save());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox buttons = new HBox(10, deleteButton, spacer, cancel, save);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        return buttons;
    }

   /* private void save() {
        Optional<String> error = onSave.apply(readInput());
        if (error.isPresent()) {
            errorLabel.setText(error.get());   // stay open and show the reason
        } else {
            close();
        }
    }*/

    public void setOnDelete(Supplier<Optional<String>> onDelete) {
        this.onDelete = Objects.requireNonNull(onDelete);
        deleteButton.setVisible(true);
        deleteButton.setManaged(true);
    }

    private void delete() {
        if (!confirmingDelete) {
            confirmingDelete = true;
            deleteButton.setText("Click again to delete");
            deleteButton.getStyleClass().add("button-danger-confirm");
            return;
        }
        Optional<String> error = onDelete.get();
        if (error.isPresent()) {
            errorLabel.setText(error.get());     // stay open and show the reason
        } else {
            close();
        }
    }
}