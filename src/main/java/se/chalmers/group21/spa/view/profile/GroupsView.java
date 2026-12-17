package se.chalmers.group21.spa.view.profile;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * Groups View
 *
 * A part of the profile page, where we display each group that the users is a part of, and what role the user has in
 * that group. The style is set using the CSS file for easier modification.
 * The individual group boxes is put in a ScrollPane so that you can scroll between the groups and don't have to display
 * everything at once.
 * @author Carl Juréus
 */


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
        getStyleClass().add("setting");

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

    /**
     * removes all the groups from the view
     */
    public void clearGroups() {
        groupBox.getChildren().clear();
    }

    /**
     * Sets the details for the group we want to display
     * @param groupName name of the group
     * @param role what role the user has in the group
     */
    public void setGroupDetails(String groupName, String role){
        Label group = new Label(groupName);
        Label roleLabel = new Label("Role: " + role);
        VBox individualGroupBox = new VBox();

        group.getStyleClass().add("subtitle");
        group.getStyleClass().add("accent-text");

        individualGroupBox.getStyleClass().add("individual-group-details");

        roleLabel.getStyleClass().add("body-text");
        roleLabel.getStyleClass().add("accent-text");
        individualGroupBox.setMaxHeight(10);
        individualGroupBox.getChildren().addAll(group, roleLabel);
        groupBox.getChildren().add(individualGroupBox);



    }
}
