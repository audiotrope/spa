package se.chalmers.group21.spa.view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class HomePageView extends VBox {
    private Label title;

    public HomePageView(){
        createView();
    }

    public void createView(){
        setSpacing(10);
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().add("sub-category1");

        title = new Label("Schedule placeholder");
        getChildren().addAll(title);


    }
}