package se.chalmers.group21.spa.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * This is the home page view. Here we display the differents groups that a members is a part of. This is also where you
 * navigate to your different groups. This is also where you are provided with the option to create a new group.
 *
 * This class only handles the view. It contains no logic. The controller adds the groups to the list through the
 * addGroupRow() and also ads the button navigation.
 *
 * AI helped create the lambda-function in addGroupRow().
 *
 *
 * @author Carl Juréus
 */


public class HomePageView extends VBox {
    private HeaderView header;
    private Label title;
    private Button createGroup;
    private VBox groupList;

    public HomePageView() {
        this(true);
    }

    public HomePageView(boolean showHeader) {
        createView();
        if (!showHeader) {
            getChildren().remove(header);
        }
        getStyleClass().add("home-page");
        getStylesheets().add(getClass().getResource("/theme.css").toExternalForm());
    }

    public void createView(){
        header = new HeaderView();

        title = new Label("Your groups");
        title.getStyleClass().add("title");

        createGroup = new Button("+ Create Group");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox titleRow = new HBox(title, spacer, createGroup);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        groupList = new VBox(10);


        VBox content = new VBox(25, titleRow, groupList);
        content.setPadding(new Insets(60, 50, 30, 50));
        VBox.setVgrow(content, Priority.ALWAYS);

        setSpacing(20);
        getChildren().addAll(header, content);

    }

    public void clearGroups() {
        groupList.getChildren().clear();
    }

    public void addGroupRow(String groupName, Runnable onGoTo){
        Label nameLabel = new Label(groupName);
        nameLabel.getStyleClass().add("group-row-name");


        Button goToButton = new Button("Go to");
        goToButton.getStyleClass().add("pill-button");

        //Help from AI
        goToButton.setOnAction(e -> onGoTo.run());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(nameLabel, spacer, goToButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("group-box");

        groupList.getChildren().add(row);
    }

    public Button getCreateGroup() {
        return createGroup;

    }
}
