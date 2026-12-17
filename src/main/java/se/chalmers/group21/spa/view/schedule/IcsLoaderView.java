package se.chalmers.group21.spa.view.schedule;

import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import se.chalmers.group21.spa.model.schedule.providers.IcsImporter;

/**
 * IcsLoaderView is a pop-up window where the user can paste a link to their
 * schedule from TimeEdit. It checks that the link is not empty and that it
 * is an .ics link, and shows an error message otherwise. When the user clicks
 * "Import", the link is sent back through a callback, so the view does not
 * change the model itself. The import itself is not connected yet.
 *
 * This JavaFX class has been fully generated with AI (Claude) and has been
 * reviewed by Fredrik Nilsson, as the course requires.
 *
 * @author Fredrik Nilsson
 */

// AI-generated
public class IcsLoaderView extends GridPane {
    private IcsImporter icsImporter;

    // AI-generated (Claude): colors that match the "New task" box
    private static final String TITLE_COLOR = "#1E3A5F";
    private static final String LABEL_COLOR = "#4A5A72";
    private static final String HELP_COLOR = "#756B85";
    private static final String FIELD_COLOR = "#F4F1FB";
    private static final String FIELD_BORDER = "#D9D2EE";
    private static final String CANCEL_COLOR = "#ECE8F7";
    private static final String ERROR_COLOR = "#C0392B";

    private final TextField linkField = new TextField();
    private final Label errorLabel = new Label();
    private final Consumer<String> onImport;

    public IcsLoaderView(Consumer<String> onImport, Runnable onClose) {
        this.onImport = onImport;

        Label title = new Label("Import schedule");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + TITLE_COLOR + ";");

        Label fieldLabel = new Label("ICS link");
        fieldLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: " + LABEL_COLOR + ";");

        linkField.setPromptText("https://cloud.timeedit.net/.../schedule.ics");
        setFieldBorder(FIELD_BORDER);
        linkField.setOnAction(e -> tryImport()); // Enter in the field = import
        // remove the error message as soon as you start typing again
        linkField.textProperty().addListener((obs, oldText, newText) -> errorLabel.setText(""));
        // AI-generated (Claude): dark border while the field is selected, like in "New
        // task"
        linkField.focusedProperty()
                .addListener((obs, wasFocused, isFocused) -> setFieldBorder(isFocused ? TITLE_COLOR : FIELD_BORDER));

        Label help = new Label("Paste the subscription link from TimeEdit.");
        help.setWrapText(true); // wrap the text if the box gets narrow
        help.setStyle("-fx-font-size: 12px; -fx-text-fill: " + HELP_COLOR + ";");

        errorLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + ERROR_COLOR + ";");

        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle(buttonStyle(CANCEL_COLOR, TITLE_COLOR));
        cancelButton.setOnAction(e -> onClose.run());

        Button importButton = new Button("Import");
        importButton.setStyle(buttonStyle(TITLE_COLOR, "white"));
        importButton.setOnAction(e -> tryImport());

        HBox buttons = new HBox(10, cancelButton, importButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setPadding(new Insets(10, 0, 0, 0));

        // one column that takes all the width
        ColumnConstraints mainColumn = new ColumnConstraints();
        mainColumn.setHgrow(Priority.ALWAYS);
        getColumnConstraints().add(mainColumn);

        add(title, 0, 0);
        add(fieldLabel, 0, 1);
        add(linkField, 0, 2);
        add(help, 0, 3);
        add(errorLabel, 0, 4);
        add(buttons, 0, 5);

        setVgap(6);
        GridPane.setMargin(title, new Insets(0, 0, 8, 0));
        setPadding(new Insets(22, 24, 22, 24));
        setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        // max 420 wide and only as tall as the content, but it may shrink in small
        // windows
        setPrefWidth(420);
        setMaxWidth(420);
        setMaxHeight(Region.USE_PREF_SIZE);
    }

    // AI-generated (Claude): light purple field with rounded corners and the given
    // border color
    private void setFieldBorder(String borderColor) {
        linkField.setStyle("-fx-background-color: " + FIELD_COLOR + ";"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-radius: 8; -fx-background-radius: 8;"
                + "-fx-pref-height: 38px; -fx-font-size: 13px;"
                + "-fx-text-fill: #332846; -fx-prompt-text-fill: #8A80A0;");
    }

    // AI-generated (Claude): rounded button with the given colors
    private String buttonStyle(String background, String text) {
        return "-fx-background-color: " + background + "; -fx-text-fill: " + text + ";"
                + "-fx-background-radius: 8; -fx-font-size: 14px;"
                + "-fx-padding: 9 22 9 22; -fx-cursor: hand;";
    }

    // checks the link and passes it on if it looks right
    private void tryImport() {
        String link = linkField.getText().trim();
        if (link.isEmpty()) {
            errorLabel.setText("Paste a link first.");
        } else if (!link.toLowerCase().contains(".ics")) {
            errorLabel.setText("The link must be an .ics link.");
        } else {
            onImport.accept(link);
        }
    }
}