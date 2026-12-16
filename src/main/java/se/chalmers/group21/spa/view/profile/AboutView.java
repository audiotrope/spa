package se.chalmers.group21.spa.view.profile;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * A simple view that just shows a text that informs about us, and what our goal is.
 * For the 'About box' in the profile page
 * @author Carl Juréus
 */

public class AboutView extends VBox {
    private Label title;
    private Label information;

    public AboutView(){
        createView();
    }

    public void createView(){
        setSpacing(10);
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().add("setting");

        title = new Label("About us");
        title.getStyleClass().add("title-dark");


        //Here we can change what it says under the "about us" title
        information = new Label(
                "The Student Planing App was created by students for everyone working in group projects. Our goal " +
                        "is to make group projects as hassle free as possible");
        information.setWrapText(true);
        getChildren().addAll(title,information);


    }
}
