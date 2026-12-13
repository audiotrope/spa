package se.chalmers.group21.spa.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Accordion;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.Node;

/**
 * The profile view. Displays the different subviews, user details, groups,
 * settings and about views.
 * In profile view the users can see what groups they are in, and what role they
 * have in the groups.
 * The users can also change their username.
 * The view has no application logic. The controllers provide relevant
 * information for the different subviews.
 * The profile view only provides a layout where you can put the other views.
 * The profile view is modular in the sense
 * that you can simply put in any other view you want to display in the grid.
 * What is not modular at the moment is the SPA text displayed above the grid.
 * This is hard coded and could be replaced
 * with a logo view.
 * 
 * @author Carl Juréus
 */

public class ProfileView {

    private VBox root;
    private Button profileButton;
    private UserDetailsView userDetails;
    private GroupsView groupsView;
    private AboutView aboutView;
    private SettingsView settingsView;
    private Label headding;
    private Button backButton;
    private StackPane scheduleHolder;

    public ProfileView() {
        createView();

    }

    private void createView() {
        userDetails = new UserDetailsView();
        groupsView = new GroupsView();
        aboutView = new AboutView();
        settingsView = new SettingsView();
        headding = new Label();
        backButton = new Button("Home");
        backButton.getStyleClass().add("groups-scroll");

        VBox left = new VBox(30, headding, userDetails);
        left.getStyleClass().add("profile-page-right");
        left.setPadding(new Insets(40));
        left.setAlignment(Pos.TOP_LEFT);

        VBox.setVgrow(userDetails, Priority.ALWAYS);
        userDetails.setMaxHeight(Double.MAX_VALUE);

        groupsView.setPrefHeight(250);

        TitledPane groupsPane = new TitledPane("My groups", groupsView);
        groupsPane.setPadding(new Insets(5));
        groupsPane.getStyleClass().add("panes");

        TitledPane aboutPane = new TitledPane("About SPA", aboutView);
        aboutPane.setPadding(new Insets(5));
        aboutPane.getStyleClass().add("panes");

        TitledPane settingsPane = new TitledPane("Settings", settingsView);
        settingsPane.setPadding(new Insets(5));
        settingsPane.getStyleClass().add("panes");

        scheduleHolder = new StackPane();
        scheduleHolder.setPrefHeight(600);
        TitledPane schedulePane = new TitledPane("My schedule", scheduleHolder);
        schedulePane.setPadding(new Insets(5));
        schedulePane.getStyleClass().add("panes");

        Accordion accordion = new Accordion(schedulePane, groupsPane, aboutPane, settingsPane);

        HBox topBar = new HBox(backButton);
        topBar.setAlignment(Pos.TOP_RIGHT);
        VBox right = new VBox(60, topBar, accordion);
        right.getStyleClass().add("profile-page");
        right.setPadding(new Insets(40));
        right.setAlignment(Pos.TOP_RIGHT);
        VBox.setVgrow(accordion, Priority.NEVER);

        GridPane grid = new GridPane();
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(45);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(55);
        grid.getColumnConstraints().addAll(col1, col2);

        RowConstraints r = new RowConstraints();
        r.setPercentHeight(100);
        grid.getRowConstraints().add(r);

        grid.add(left, 0, 0);
        grid.add(right, 1, 0);

        root = new VBox(grid);
        root.setFillWidth(true);
        root.getStylesheets().add(getStylesheet());
        root.setPrefSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(grid, Priority.ALWAYS);

    }

    public VBox getView() {
        return root;
    }

    public void setUserDetailsView(VBox view) {
        userDetails.getChildren().add(view);

    }

    public void setScheduleView(Node view) {
        scheduleHolder.getChildren().setAll(view);
    }

    public UserDetailsView getUserDetailsView() {
        return userDetails;
    }

    public GroupsView getGroupsView() {
        return groupsView;
    }

    public SettingsView getSettingsView() {
        return settingsView;
    }

    public Button getBackButton() {
        return backButton;
    }

    public String getStylesheet() {
        return getClass()
                .getResource("/theme.css")
                .toExternalForm();
    }

}