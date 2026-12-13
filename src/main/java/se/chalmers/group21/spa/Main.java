package se.chalmers.group21.spa;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.AppController;
import se.chalmers.group21.spa.controller.GroupPageController;
import se.chalmers.group21.spa.controller.HomePageController;
import se.chalmers.group21.spa.model.Database.SupabaseClient;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.GroupRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.UserRepoAPI;
import se.chalmers.group21.spa.service.*;
import se.chalmers.group21.spa.view.HomePageView;
import se.chalmers.group21.spa.controller.NavigationController;
import se.chalmers.group21.spa.controller.ScheduleController;
import se.chalmers.group21.spa.controller.ProfilePageControllers.ProfileController;
import se.chalmers.group21.spa.controller.SignInController;
import se.chalmers.group21.spa.controller.kanbanController.TaskDetailController;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.interfaces.BoardRepository;
import se.chalmers.group21.spa.model.interfaces.GroupRepository;
import se.chalmers.group21.spa.model.interfaces.TaskRepository;
import se.chalmers.group21.spa.model.interfaces.UserRepository;
import se.chalmers.group21.spa.model.managerKanban.BoardManager;
import se.chalmers.group21.spa.model.managerKanban.TaskManager;
import se.chalmers.group21.spa.model.memory.InMemoryBoard;
import se.chalmers.group21.spa.model.memory.InMemoryTask;
import se.chalmers.group21.spa.model.memory.InMemoryGroupRepo;
import se.chalmers.group21.spa.model.memory.InMemoryGroupScheduleRepository;
import se.chalmers.group21.spa.model.memory.InMemoryUserRepository;
import se.chalmers.group21.spa.model.memory.InMemoryUserScheduleRepository;
import se.chalmers.group21.spa.model.ScheduleManagers.GroupScheduleManager;
import se.chalmers.group21.spa.model.ScheduleManagers.ScheduleManager;
import se.chalmers.group21.spa.model.ScheduleManagers.UserScheduleManager;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.view.HeaderView;
import se.chalmers.group21.spa.model.interfaces.GroupScheduleRepository;
import se.chalmers.group21.spa.model.interfaces.UserScheduleRepository;
import se.chalmers.group21.spa.model.memory.InMemoryGroupScheduleRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Entry point for the app.
 * Responsible for initinalizing dependencies, statring Javafx and coordinating navigation between the sign in,
 * home, profile and group pages
 */
public class Main {
    private static HeaderView header;
    private static StackPane overlayHost;



    public static void main(String[] args) {
        Platform.startup(Main::show);
    }

    private static void show() {
        AppController appController = createDependencies();
        appController.start();
        createStage();
    }

    private static AppController createDependencies() { 
        BorderPane root = new BorderPane();
        header = new HeaderView();
        root.setTop(header);
        

        NavigationController navigation = new NavigationController(root);

        TaskRepository taskRepository = new InMemoryTask();
        BoardRepository boardRepository = new InMemoryBoard();
        BoardManager boardManager = new BoardManager(taskRepository, boardRepository);
        TaskManager taskManager = new TaskManager(taskRepository, boardRepository);
        GroupScheduleRepository groupScheduleRepository = new InMemoryGroupScheduleRepository();
        UserScheduleRepository userScheduleRepository = new InMemoryUserScheduleRepository();

        GroupScheduleManager groupScheduleManager = new GroupScheduleManager(groupScheduleRepository);
        UserScheduleManager userScheduleManager = new UserScheduleManager(userScheduleRepository);

        ScheduleManager scheduleManager = new ScheduleManager(userScheduleManager, groupScheduleManager);

        ScheduleController scheduleController = new ScheduleController(scheduleManager, userScheduleManager, groupScheduleManager);
        overlayHost = new StackPane(root);

        // Share the same authentication instance so database requests use the acess token from the signed in user.
        SupabaseAuthService supabaseAuth = new SupabaseAuthService();

        AuthService authService = supabaseAuth;
        SupabaseClient client = new SupabaseClient(supabaseAuth);

        UserRepository userRepository = new UserRepoAPI(client);
        UserManager userManager = new UserManager(userRepository);
        GroupRepository groupRepository = new GroupRepoAPI(client);
        GroupManager groupManager = new GroupManager(groupRepository);

        return new AppController(navigation, authService, boardManager, taskManager, scheduleController, userManager, groupManager, header, overlayHost);
    }

    private static void createStage() {
        Stage stage = new Stage();
        stage.setTitle("Student Planning App");

        Scene scene = new Scene(overlayHost, 1000, 620);
        scene.getStylesheets().add(
            Main.class.getResource("/view/taskboard.css").toExternalForm());
        stage.setScene(scene);
        stage.show();

    }
}
