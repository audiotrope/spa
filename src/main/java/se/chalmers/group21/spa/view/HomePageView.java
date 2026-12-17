package se.chalmers.group21.spa.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import se.chalmers.group21.spa.view.kanban.PersonalTasksView;

/**
 * This is the home page view. Here we display the different groups that a members is a part of. This is also where you
 * navigate to your different groups. This is also where you are provided with the option to create a new group.
 * This class only handles the view. It contains no logic. The controller adds the groups to the list through the
 * addGroupRow() and also ads the button navigation.
 * AI helped create the lambda-function in addGroupRow().
 *
 *
 * @author Carl Juréus
 */


public class HomePageView extends VBox {
    private HeaderView header;
    private Button createGroup;
    private Button update;
    private VBox groupList;
    private VBox personalTasksBox;


    public HomePageView(boolean showHeader) {
        createView();
        if (!showHeader) {
            getChildren().remove(header);
        }
        getStyleClass().add("home-page");
        getStylesheets().add(getClass().getResource("/theme.css").toExternalForm());
    }

    public void createView(){

        personalTasksBox = new VBox();
        personalTasksBox.setPadding(new Insets(60, 25, 30, 0));
        personalTasksBox.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        GridPane.setHgrow(personalTasksBox, Priority.ALWAYS);
        GridPane.setVgrow(personalTasksBox, Priority.ALWAYS);

        header = new HeaderView();

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);

        VBox.setVgrow(grid, Priority.ALWAYS);
        grid.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grid.getColumnConstraints().addAll(col1, col2);

        Label title = new Label("Your groups");
        title.getStyleClass().add("title");

        createGroup = new Button("+ Create Group");
        createGroup.getStyleClass().add("button");

        update = new Button("Update page");
        update.getStyleClass().add("button");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label space = new Label(" || ");

        HBox titleRow = new HBox(title, spacer, createGroup, space, update);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        groupList = new VBox(10);
        ScrollPane scrollPane = new ScrollPane(groupList);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        scrollPane.getStyleClass().add("groups-scroll");

        VBox content = new VBox(25, titleRow, scrollPane);

        content.setPadding(new Insets(60, 50, 30, 50));
        VBox.setVgrow(content, Priority.ALWAYS);

        setSpacing(20);
        grid.add(content,0,0);
        grid.add(personalTasksBox,1,0);
        getChildren().addAll(header, grid);

    }

    public void clearGroups() {
        groupList.getChildren().clear();
    }

    /**
     * creates a row with names of groups and a button with a runnable
     * @param onGoTo the action that is performed when button is pressed
     */
    public void addGroupRow(String groupName, Runnable onGoTo){
        Label nameLabel = new Label(groupName);
        nameLabel.getStyleClass().add("group-row-name");


        Button goToButton = new Button("Go to");
        goToButton.getStyleClass().add("button");
        goToButton.getStyleClass().add("pill-button");

        //Help from AI
        goToButton.setOnAction(e -> onGoTo.run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(nameLabel, spacer, goToButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("homepage-group-box");

        groupList.getChildren().add(row);
    }

    public Button getCreateGroup() {
        return createGroup;
    }
    public Button getUpdateButton() {
        return update;
    }

    public void setPersonalTasksView(PersonalTasksView view) {
        personalTasksBox.getChildren().setAll(view);
        VBox.setVgrow(view, Priority.ALWAYS);
        view.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    }
}
