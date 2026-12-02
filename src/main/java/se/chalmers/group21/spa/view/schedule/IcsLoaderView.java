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

// AI-genererad (Claude): ruta där man klistrar in en ics-länk
public class IcsLoaderView extends GridPane {

    private final TextField linkField = new TextField();
    private final Label errorLabel = new Label();
    private final Consumer<String> onImport;

    public IcsLoaderView(Consumer<String> onImport, Runnable onClose) {
        this.onImport = onImport;

        Label title = new Label("Importera schema");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button closeButton = new Button("✕");
        closeButton.setStyle("-fx-background-color: transparent; -fx-font-size: 14px;");
        closeButton.setOnAction(e -> onClose.run());

        Label description = new Label("Klistra in en ics-länk från TimeEdit, Google Kalender eller Outlook.");
        description.setWrapText(true); // radbryt om rutan blir smal
        description.setStyle("-fx-text-fill: #666666;");

        linkField.setPromptText("https://cloud.timeedit.net/.../schema.ics");
        linkField.setOnAction(e -> tryImport()); // Enter i fältet = importera
        // ta bort felmeddelandet så fort man börjar skriva igen
        linkField.textProperty().addListener((obs, oldText, newText) -> errorLabel.setText(""));

        errorLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px;");

        Button cancelButton = new Button("Avbryt");
        cancelButton.setOnAction(e -> onClose.run());

        Button importButton = new Button("Importera");
        importButton.setStyle("-fx-background-color: #4fa9c4; -fx-text-fill: white;");
        importButton.setOnAction(e -> tryImport());

        HBox buttons = new HBox(8, cancelButton, importButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        // kolumn 0 tar all bredd, kolumn 1 är bara för krysset
        ColumnConstraints mainColumn = new ColumnConstraints();
        mainColumn.setHgrow(Priority.ALWAYS);
        getColumnConstraints().addAll(mainColumn, new ColumnConstraints());

        add(title, 0, 0);
        add(closeButton, 1, 0);
        add(description, 0, 1, 2, 1);
        add(linkField, 0, 2, 2, 1);
        add(errorLabel, 0, 3, 2, 1);
        add(buttons, 0, 4, 2, 1);

        setVgap(10);
        setPadding(new Insets(20, 24, 20, 24));
        setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        // max 420 bred och bara så hög som innehållet, men får krympa i små fönster
        setPrefWidth(420);
        setMaxWidth(420);
        setMaxHeight(Region.USE_PREF_SIZE);
    }

    // kontrollerar länken och skickar den vidare om den ser rätt ut
    private void tryImport() {
        String link = linkField.getText().trim();
        if (link.isEmpty()) {
            errorLabel.setText("Klistra in en länk först.");
        } else if (!link.toLowerCase().contains(".ics")) {
            errorLabel.setText("Länken måste vara en .ics-länk.");
        } else {
            onImport.accept(link);
        }
    }
}