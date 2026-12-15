package se.chalmers.group21.spa.view;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.schedule.IntegrationsController;


public class IntegrationsPreviewApp extends Application {

    @Override
    public void start(Stage stage) {
        IntegrationsController integrationsController = new IntegrationsController();
        VBox root = new VBox();
        IntegrationsView integrationsView = integrationsController.getView();
        integrationsView.getStyleClass().add("board-background");
        root.getChildren().add(integrationsView);

        Scene scene = new Scene(root, 1320, 620);
        scene.getStylesheets().add(getClass().getResource("/view/taskboard.css").toExternalForm());
        stage.setTitle("Board preview");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}