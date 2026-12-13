package se.chalmers.group21.spa.view;

import javafx.application.Platform;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import se.chalmers.group21.spa.view.kanban.AssigneeOption;
import se.chalmers.group21.spa.view.kanban.TaskDetailViewModel;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Panel for adding a member to a group by typing the member's username. It is shown on top of the rest of the
 * application in the same window, so it shares the application's stylesheet. The view contains no business logic.
 * When the user presses Add, the username is handed to a handler set by the controller. The handler returns an
 * error message if the member cannot be added, and the panel then stays open and shows the message.
 *
 * The structure of this file was originally taken from TaskDetailView and was refactored by me
 * to fit for add member panel instead. TaskDetailView has a structure that was made by AI.
 * @author Thyra Öfverström
 */
public class AddMemberDetailView extends StackPane {
    private final TextField usernameField = new TextField();
    private final Label errorLabel = new Label();

    private StackPane host;
    private Function<String, Optional<String>> onAdd = username -> Optional.empty();

    public AddMemberDetailView(AddMemberDetailViewModel viewModel) {
        getStyleClass().add("overlay-backdrop");
        setAlignment(Pos.CENTER);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setOnMouseClicked(event -> {
            if (event.getTarget() == this) {
                close();
            }
        });

        usernameField.setPromptText("Username");
        usernameField.setOnAction(event -> add());
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setWrapText(true);

        getChildren().add(createPanel(viewModel));
    }

    public void setOnAdd(Function<String, Optional<String>> onAdd) {
        this.onAdd = Objects.requireNonNull(onAdd);
    }

    public void showIn(StackPane host) {
        this.host = host;
        host.getChildren().add(this);
        Platform.runLater(usernameField::requestFocus);
    }

    public void close() {
        if (host != null) {
            host.getChildren().remove(this);
        }
    }

    private VBox createPanel(AddMemberDetailViewModel viewModel) {
        Label heading = new Label("Add member to " + viewModel.groupName());
        heading.getStyleClass().add("detail-heading");
        heading.setWrapText(true);

        Label fieldLabel = new Label("Username");
        fieldLabel.getStyleClass().add("field-label");

        VBox panel = new VBox(14, heading, new VBox(4, fieldLabel, usernameField), errorLabel, createButtons());
        panel.getStyleClass().add("detail-panel");
        panel.setMaxWidth(420);
        panel.setMaxHeight(Region.USE_PREF_SIZE);
        panel.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                close();
            }
        });
        return panel;
    }

    private HBox createButtons() {
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("button-secondary");
        cancel.setOnAction(event -> close());

        Button add = new Button("Add");
        add.getStyleClass().add("button-primary");
        add.setOnAction(event -> add());

        HBox buttons = new HBox(10, cancel, add);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        return buttons;
    }

    private void add() {
        Optional<String> error = onAdd.apply(usernameField.getText());
        if (error.isPresent()) {
            errorLabel.setText(error.get());
        } else {
            close();
        }
    }
}
