package se.chalmers.group21.spa.view;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

/**
 * The profile view. Displays the different subviews, user details, groups, settings and about views.
 * In profile view the users can see what groups they are in, and what role they have in the groups.
 * The users can also change their username.
 * The view has no application logic. The controllers provide relevant information for the different subviews.
 * The profile view only provides a layout where you can put the other views. The profile view is modular in the sense
 * that you can simply put in any other view you want to display in the grid.
 * What is not modular at the moment is the SPA text displayed above the grid. This is hard coded and could be replaced
 * with a logo view.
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

    public ProfileView() {
        createView();

    }

    private void createView() {
        userDetails = new UserDetailsView();
        groupsView = new GroupsView();
        aboutView = new AboutView();
        settingsView = new SettingsView();
        headding = new Label();

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));
        root = new VBox();
        root.getStyleClass().add("profile-page");
        root.getStylesheets().add(getStylesheet());


        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(58);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(21);

        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(21);

        grid.getColumnConstraints().addAll(col1, col2, col3);


        RowConstraints headerRow = new RowConstraints();
        headerRow.setPercentHeight(15);
        headerRow.setMinHeight(0);

        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(40);
        row1.setMinHeight(0);


        RowConstraints row2 = new RowConstraints();
        row2.setPercentHeight(45);
        row2.setMinHeight(0);

        grid.getRowConstraints().addAll(headerRow, row1, row2);


        backButton = new Button("← Back");
        HBox topBar = new HBox(backButton);
        topBar.setPadding(new Insets(20, 20, 0, 20));




        groupsView.setMinHeight(0);
        GridPane.setVgrow(groupsView, Priority.ALWAYS);
        VBox spa = new VBox();
        headding.setText("SPA");
        spa.setPadding(new Insets(25, 0,0,15));
        headding.getStyleClass().add("main-title");
        spa.getChildren().add(headding);


        grid.add(topBar, 0,0,1,3);
        grid.add(userDetails, 0, 1, 1, 2);
        grid.add(groupsView, 1, 1, 2, 1);
        grid.add(aboutView, 1, 2);
        grid.add(settingsView, 2, 2);

        root.setFillWidth(true);
        root.setPrefSize(Double.MAX_VALUE, Double.MAX_VALUE);


        VBox.setVgrow(grid, Priority.ALWAYS);

        grid.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        grid.setMinSize(0, 0);

        root.getChildren().add(grid);
    }

    public VBox getView() {
        return root;
    }


    public void setUserDetailsView(VBox view){
        userDetails.getChildren().add(view);

    }
    public UserDetailsView getUserDetailsView() {
        return userDetails;
    }

    public GroupsView getGroupsView(){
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