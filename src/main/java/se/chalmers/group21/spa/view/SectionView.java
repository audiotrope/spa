package se.chalmers.group21.spa.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * This file was made by AI.
 * A heading with a short description above some content, used as the frame of a tab. It knows nothing about what
 * the content is, so it can be reused by any tab, and it gives all tabs the same look.
 * @author Thyra Öfverström
 */
public class SectionView extends VBox {
    public SectionView(String title, String description, Node content) {
        setSpacing(6);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");
        Label descriptionLabel = new Label(description);
        descriptionLabel.getStyleClass().add("section-description");

        VBox.setMargin(content, new Insets(18, 0, 0, 0));
        VBox.setVgrow(content, Priority.ALWAYS);
        getChildren().addAll(titleLabel, descriptionLabel, content);
    }
}
