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
    private StackPane host;
    private Function<String, Optional<String>> onAdd;

    public AddMemberDetailView(AddMemberDetailViewModel viewModel) {
        Label heading = new Label("Add member to " + viewModel.groupName());
        heading.getStyleClass().add("detail-heading");

        Label fieldLabel = new Label("Username");
        fieldLabel.getStyleClass().add("field-label");
        //usernameField.setOnAction(event -> add());

        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("button-secondary");
        cancel.setOnAction(event -> close());
        Button add = new Button("Add");
        add.getStyleClass().add("button-primary");
        //add.setOnAction(event -> add());
        HBox buttons = new HBox(10, cancel, add);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox panel = new VBox(14, heading, new VBox(4, fieldLabel/*usernameField*/), errorLabel, buttons);
        panel.getStyleClass().add("detail-panel");
        panel.setMaxWidth(420);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        createPanel(panel);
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

    private VBox createPanel(VBox panel) {
        panel.getStyleClass().add("detail-panel");
        panel.setMaxWidth(420);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        panel.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                close();
            }
        });

        panel.getChildren().addAll(errorLabel);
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

    public void setOnAdd(Function<String, Optional<String>> onAdd) {
        this.onAdd = Objects.requireNonNull(onAdd);
    }

   /* private void save() {
        Optional<String> error = onSave.apply(readInput());
        if (error.isPresent()) {
            errorLabel.setText(error.get());   // stay open and show the reason
        } else {
            close();
        }
    }*/

}