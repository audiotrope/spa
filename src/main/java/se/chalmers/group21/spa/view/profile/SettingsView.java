package se.chalmers.group21.spa.view.profile;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
/**
 * This is the Settings view. This is where the users can change their username. The view don't provide and logic on how
 * the change is made. The logic is handeld by the controller. The settings view is then used in the profile view.
 *
 * @author Carl Juréus
 */
public class SettingsView extends VBox {

    private Label title;
    private Label usernameLabel;
    private TextField usernameField;
    private Button saveButton;
    private Label feedbackLabel;

    public SettingsView() {
        createView();
    }

    private void createView() {
        setSpacing(15);
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().add("setting");
        title = new Label("Settings");
        title.getStyleClass().add("title-dark");

        usernameLabel = new Label("Change username");
        usernameField = new TextField();
        usernameField.setPromptText("Enter new username");

        saveButton = new Button("Save");

        feedbackLabel = new Label();
        feedbackLabel.setWrapText(true);


        getChildren().addAll(
                title,
                usernameLabel,
                usernameField,
                saveButton,
                feedbackLabel
        );
    }

    public String getUsernameInput() {
        return usernameField.getText();
    }

    public void setFeedback(String message) {
        feedbackLabel.setText(message);
    }

    public void setUsername(String username) {
        usernameField.setText(username);
    }

    public Button getSaveButton() {
        return saveButton;
    }
}