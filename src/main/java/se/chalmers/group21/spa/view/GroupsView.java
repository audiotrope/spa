package se.chalmers.group21.spa.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class GroupsView extends VBox {
    private Label groupsLabel;
    private ScrollPane scrollPane;
    private VBox groupBox;

    public GroupsView(){
        createView();
    }

    public void createView(){
        setSpacing(15);
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().add("sub-category2");

        groupsLabel = new Label("Groups");
        groupsLabel.getStyleClass().add("title");
        groupsLabel.getStyleClass().add("accent-text-dark");

        groupBox = new VBox(10);
        groupBox.setAlignment(Pos.TOP_CENTER);



        scrollPane = new ScrollPane(groupBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setMaxHeight(Double.MAX_VALUE);
        scrollPane.getStyleClass().add("groups-scroll");
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");


        getChildren().addAll(groupsLabel, scrollPane);

    }
    public void clearGroups() {
        groupBox.getChildren().clear();
    }

    public void setGroupDetails(String groupName, String role){
        Label group = new Label(groupName);
        Label roleLabel = new Label("Role: " + role);
        VBox individualGroupBox = new VBox();

        group.getStyleClass().add("subtitle");
        group.getStyleClass().add("accent-text");

        individualGroupBox.getStyleClass().add("group-details");

        roleLabel.getStyleClass().add("body-text");
        roleLabel.getStyleClass().add("accent-text");

        individualGroupBox.getChildren().addAll(group, roleLabel);
        groupBox.getChildren().add(individualGroupBox);



    }
}
