package se.chalmers.group21.spa.view;

import javafx.application.Platform;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import se.chalmers.group21.spa.view.records.AddMemberDetailViewModel;

import java.util.*;
import java.util.function.Function;

/**
 * Panel for adding a member to a group by typing the member's username. It is shown on top of the rest of the
 * application in the same window, just like TaskDetailView. The view contains no business logic.
 * When the user presses Add, the username is handed to a handler set by the controller. The handler returns an
 * error message if the member cannot be added, and the panel then stays open and shows the message.
 *
 * The structure of this file was taken from TaskDetailView and was refactored by me
 * to fit for add member panel instead.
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

    /**
     * Sets what happens when a user press add button
     * @param onAdd
     */
    public void setOnAdd(Function<String, Optional<String>> onAdd) {
        this.onAdd = Objects.requireNonNull(onAdd);
    }

    /**
     * Shows the panel on top of the content window
     * @param host
     */
    public void showIn(StackPane host) {
        this.host = host;
        host.getChildren().add(this);
        Platform.runLater(usernameField::requestFocus);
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
     * @param viewModel
     * @return VBox
     */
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

    /**
     * Creates all the buttons
     * @return HBox
     */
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

    /**
     * Hands the input to add the user and close panel or show an error message
     */
    private void add() {
        Optional<String> error = onAdd.apply(usernameField.getText());
        if (error.isPresent()) {
            errorLabel.setText(error.get());
        } else {
            close();
        }
    }
}
