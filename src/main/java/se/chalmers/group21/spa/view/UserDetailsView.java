package se.chalmers.group21.spa.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

/**
 * This is the user details view. This is where we display the username and the users unique code. The view has no
 * application logic and only displays what the controller provides.
 *
 * @author Carl Juréus
 */

public class UserDetailsView extends VBox{
    private Label nameLabel;
    private Label userIdLabel;


    public UserDetailsView() {
        createView();
    }

    private void createView() {
        setSpacing(10);
        setAlignment(Pos.TOP_LEFT);
        getStyleClass().add("profile-details");
        nameLabel = new Label();
        userIdLabel = new Label();

        nameLabel.getStyleClass().add("title");
        nameLabel.getStyleClass().add("accent-text");
        nameLabel.setPadding(new Insets(100,0,5,0));

        userIdLabel.getStyleClass().add("body-text");



        getChildren().addAll(createProfileIcon(),nameLabel, userIdLabel);


    }
    public void setUserDetails(String username, String userId){
        Label text = new Label("User-ID: ");

        text.setStyle("\"-fx-font-size: 16px;\" +\n"
                + "    \"-fx-text-fill: black;\"");
        nameLabel.setText(username);
        userIdLabel.setText("User-ID: " + userId);

    }
    //AI created profile icon
    private StackPane createProfileIcon() {
        // Huvud
        Circle head = new Circle(17, Color.web("#0d0d0d"));
        head.setTranslateY(-18);

        // Axlar/kropp
        Rectangle body = new Rectangle(54, 36);
        body.setArcWidth(40);
        body.setArcHeight(40);
        body.setFill(Color.web("#0d0d0d"));
        body.setTranslateY(20);

        StackPane box = new StackPane(body, head);
        box.getStyleClass().add("profile-icon-box");
        box.setPrefSize(90, 90);
        box.setMinSize(90, 90);
        box.setMaxSize(90, 90);
        return box;
    }

}
