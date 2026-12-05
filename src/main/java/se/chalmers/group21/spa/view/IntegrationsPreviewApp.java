package se.chalmers.group21.spa.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.IntegrationsController;
import se.chalmers.group21.spa.controller.ToDoController.BoardController;
import se.chalmers.group21.spa.controller.ToDoController.TaskCardController;
import se.chalmers.group21.spa.controller.ToDoController.TaskDetailController;
import se.chalmers.group21.spa.controller.ToDoController.TaskListController;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Interfaces.BoardRepository;
import se.chalmers.group21.spa.model.Interfaces.TaskRepository;
import se.chalmers.group21.spa.model.ManagerTodo.BoardManager;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.Memory.InMemoryBoard;
import se.chalmers.group21.spa.model.Memory.InMemoryTask;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.entities.Board;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.view.ToDo.BoardView;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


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