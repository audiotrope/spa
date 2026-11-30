package se.chalmers.group21.spa.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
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
import se.chalmers.group21.spa.model.enums.Status;
import se.chalmers.group21.spa.view.ToDo.BoardView;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * This file is just to preview the view for a kanban board and will be extended and after that deleted when
 * all the views are done.
 * @author Thyra Öfverström
 */

public class BoardPreviewApp extends Application {

    @Override
    public void start(Stage stage) {
        TaskRepository taskRepository = new InMemoryTask();
        BoardRepository boardRepository = new InMemoryBoard();
        TaskManager taskManager = new TaskManager(taskRepository, boardRepository);
        BoardManager boardManager = new BoardManager(taskRepository, boardRepository);

        User creator = new User("Thyra");
        Group group = new Group("Data structure", creator);
        group.addMember(new User("Calle"));

        Board board = boardManager.createBoard(group.getGroupCode());
        List<TaskList> lists = boardManager.getTaskLists(board.getId());
        TaskList ongoing = lists.get(0);
        TaskList todo = lists.get(1);

        taskManager.createGroupTask("MVP", "KÄMPA",
                LocalDate.now().plusDays(2), board.getId(), ongoing.getId(), Set.of(creator.getUserId()));
        taskManager.createGroupTask("SDD", "UML diagram",
                LocalDate.now().minusDays(1), board.getId(), ongoing.getId(), null);
        taskManager.createGroupTask("RAD", null,
                LocalDate.now().plusDays(10), board.getId(), todo.getId(), null);

        StackPane overlayHost = new StackPane();
        TaskDetailController detailController = new TaskDetailController(taskManager, overlayHost, group);
        TaskCardController cardController = new TaskCardController(detailController);
        TaskListController listController = new TaskListController(taskManager, cardController, detailController);
        BoardController boardController = new BoardController(boardManager, listController);

        BoardView boardView = boardController.createView(board.getId());
        StackPane page = new StackPane(boardView);
        page.setPadding(new Insets(20));
        page.getStyleClass().add("board-background");
        overlayHost.getChildren().add(page);

        Scene scene = new Scene(overlayHost, 1320, 620);
        scene.getStylesheets().add(getClass().getResource("/view/taskboard.css").toExternalForm());
        stage.setTitle("Board preview");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}