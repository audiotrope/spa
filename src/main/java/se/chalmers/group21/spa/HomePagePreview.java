package se.chalmers.group21.spa;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.ProfilePageControllers.GroupDetailsController;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.Interfaces.BoardRepository;
import se.chalmers.group21.spa.model.Interfaces.TaskRepository;
import se.chalmers.group21.spa.model.ManagerTodo.BoardManager;
import se.chalmers.group21.spa.model.Memory.InMemoryBoard;
import se.chalmers.group21.spa.model.Memory.InMemoryGroupRepo;
import se.chalmers.group21.spa.model.Memory.InMemoryTask;
import se.chalmers.group21.spa.model.Memory.InMemoryUserRepository;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.view.GroupsView;
import se.chalmers.group21.spa.view.HomePageController;
import se.chalmers.group21.spa.view.HomePageView;

public class HomePagePreview extends Application {
    @Override
    public void start(Stage stage) {
        InMemoryUserRepository userRepo = new InMemoryUserRepository();
        InMemoryGroupRepo groupRepo = new InMemoryGroupRepo(userRepo);
        GroupManager manager = new GroupManager(groupRepo);

        TaskRepository taskRepository = new InMemoryTask();
        BoardRepository boardRepository = new InMemoryBoard();
        BoardManager boardManager = new BoardManager(taskRepository, boardRepository);

        User user = new User("testuser");
        userRepo.saveUser(user);

        manager.createGroup("Data structures", user);
        manager.createGroup("Databases", user);
        manager.createGroup("Algorithms", user);

        HomePageController controller = new HomePageController(
                user, manager, new HomePageView(),
                group -> System.out.println("Go to: " + group.getGroupName()), boardManager
        );
        HomePageView view = controller.getView();
        Scene scene = new Scene(view, 1000, 800);
        scene.getStylesheets().add(
                getClass().getResource("/theme.css").toExternalForm());
        stage.setScene(scene);

        stage.setScene(scene);
        stage.show();
    }


    public static void main(String[] args) {
        launch(args);
    }


}
