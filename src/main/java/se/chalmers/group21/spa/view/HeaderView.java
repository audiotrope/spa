package se.chalmers.group21.spa.view;

import javafx.geometry.Insets;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;


public class HeaderView extends HBox {
    private final Hyperlink userLabel = new Hyperlink("Profile"); // Replace with a profile icon

    public HeaderView() {
        getStylesheets().add(HeaderView.class.getResource("/header.css").toExternalForm());
        getStyleClass().add("header");

        Label title = new Label("SPA");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        setPadding(new Insets(0, 20, 0, 20));

        userLabel.setDisable(true);

        getChildren().addAll(title, spacer, userLabel);
    }

    public void setOnProfile(Runnable onProfile) {
        userLabel.setOnAction(event -> onProfile.run());
        userLabel.setDisable(false);
    }
}
