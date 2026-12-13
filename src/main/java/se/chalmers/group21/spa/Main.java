package se.chalmers.group21.spa;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.AppController;
import se.chalmers.group21.spa.model.Database.SupabaseClient;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.BoardRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.GroupRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.TaskRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.UserRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.UserScheduleRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.GroupScheduleRepoAPI;
import se.chalmers.group21.spa.service.SupabaseAuthService;
import se.chalmers.group21.spa.controller.NavigationController;
import se.chalmers.group21.spa.controller.ScheduleController;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.interfaces.BoardRepository;
import se.chalmers.group21.spa.model.interfaces.GroupRepository;
import se.chalmers.group21.spa.model.interfaces.TaskRepository;
import se.chalmers.group21.spa.model.interfaces.UserRepository;
import se.chalmers.group21.spa.model.managerKanban.BoardManager;
import se.chalmers.group21.spa.model.managerKanban.TaskManager;
import se.chalmers.group21.spa.model.ScheduleManagers.GroupScheduleManager;
import se.chalmers.group21.spa.model.ScheduleManagers.ScheduleManager;
import se.chalmers.group21.spa.model.ScheduleManagers.UserScheduleManager;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.view.HeaderView;
import se.chalmers.group21.spa.model.interfaces.GroupScheduleRepository;
import se.chalmers.group21.spa.model.interfaces.UserScheduleRepository;

/** Initializes application dependencies and starts JavaFX. */
public class Main {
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
        HeaderView header = new HeaderView();
        root.setTop(header);
        overlayHost = new StackPane(root);
        NavigationController navigation = new NavigationController(root);

        // All repositories use the access token from the same sign-in session.
        SupabaseAuthService authService = new SupabaseAuthService();
        SupabaseClient client = new SupabaseClient(authService);

        UserRepository userRepository = new UserRepoAPI(client);
        UserManager userManager = new UserManager(userRepository);
        GroupRepository groupRepository = new GroupRepoAPI(client);
        GroupManager groupManager = new GroupManager(groupRepository);

        TaskRepository taskRepository = new TaskRepoAPI(client);
        BoardRepository boardRepository = new BoardRepoAPI(client);
        BoardManager boardManager = new BoardManager(taskRepository, boardRepository);
        TaskManager taskManager = new TaskManager(taskRepository, boardRepository);

        UserScheduleRepository userScheduleRepository = new UserScheduleRepoAPI(client);
        GroupScheduleRepository groupScheduleRepository = new GroupScheduleRepoAPI(client, userScheduleRepository);
        GroupScheduleManager groupScheduleManager = new GroupScheduleManager(groupScheduleRepository);
        UserScheduleManager userScheduleManager = new UserScheduleManager(userScheduleRepository);
        ScheduleManager scheduleManager = new ScheduleManager(userScheduleManager, groupScheduleManager);
        ScheduleController scheduleController = new ScheduleController(
                scheduleManager, userScheduleManager, groupScheduleManager);

        return new AppController(navigation, authService, boardManager, taskManager,
                scheduleController, userManager, groupManager, header, overlayHost);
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
