package se.chalmers.group21.spa.view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.InputEvent;
import javafx.scene.layout.VBox;
import javafx.event.EventHandler;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;


public class IntegrationsView extends VBox {

    private ObservableList<Node> hiddenChildren;

    public IntegrationsView(
        EventHandler<ActionEvent> cancelEvent, 
        EventHandler<ActionEvent> timeEditEvent,
        EventHandler<ActionEvent> icsFileEvent){
        createView(cancelEvent,timeEditEvent,icsFileEvent);
    }

    private Button integrationButton(String title, EventHandler<ActionEvent> handler){

        Button button = new Button(title);

        button.setAlignment(Pos.CENTER);

        button.setPrefWidth(this.getPrefWidth());

        button.getStyleClass().add("button-primary");

        button.setOnAction(handler);

        return button;
    }

    private Button cancelButton(EventHandler<ActionEvent> handler){

        Button button = new Button("Cancel");

        button.setAlignment(Pos.CENTER);

        button.setPrefWidth(this.getPrefWidth());

        button.getStyleClass().add("button-primary"); 

        button.setOnAction(handler);
        
        return button;
    }

    public void createView(
        EventHandler<ActionEvent> cancelEvent, 
        EventHandler<ActionEvent> timeEditEvent,
        EventHandler<ActionEvent> icsFileEvent
    ) {
        this.getChildren().clear();
        setSpacing(10);
        setAlignment(Pos.CENTER);
        getStyleClass().add("detail-heading");

        Label title = new Label("Integrations");
        title.getStyleClass().add("list-title");



        this.setAlignment(Pos.CENTER);
        
        this.setPrefWidth(300);

        Button timeEditButton = integrationButton("TimeEdit",timeEditEvent);

        Button icsFileButton = integrationButton(".Ics file",icsFileEvent);

        getChildren().addAll(
            title,
            timeEditButton,
            icsFileButton

        );     
    }

    /**
     * A generic component that is used for all the input in the app
     * regarding integrations.
     * 
     *
     * @author Joseph Odell
     */
    public void promptView( EventHandler<ActionEvent> cancelEvent, String... fields) {
        this.getChildren().clear();
        for (String string : fields) {
            TextField field = new TextField();
            field.setPromptText(string);
            getChildren().add(field);
        }
        getChildren().add(cancelButton(cancelEvent));
    }
    
    public void cancelPrompt(){
        this.getChildren().clear();
        this.getChildren().addAll(hiddenChildren);
    }
}