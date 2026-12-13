package se.chalmers.group21.spa;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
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
    private static NavigationController navigation;
    private static AuthService authService;
    private static HeaderView header;
    private static StackPane overlayHost;
    private static BoardManager boardManager;
    private static TaskManager taskManager;
    private static ScheduleController scheduleController;
    private static UserManager userManager;
    private static GroupManager groupManager;


    public static void main(String[] args) {
        Platform.startup(Main::show);
    }

    private static void show() {
        createDependencies();
        showSignIn();
        createStage();
    }

    private static void createDependencies() {
        BorderPane root = new BorderPane();
        header = new HeaderView();
        root.setTop(header);
        

        navigation = new NavigationController(root);

        TaskRepository taskRepository = new InMemoryTask();
        BoardRepository boardRepository = new InMemoryBoard();
        boardManager = new BoardManager(taskRepository, boardRepository);
        taskManager = new TaskManager(taskRepository, boardRepository);
        GroupScheduleRepository groupScheduleRepository = new InMemoryGroupScheduleRepository();
        UserScheduleRepository userScheduleRepository = new InMemoryUserScheduleRepository();

        GroupScheduleManager groupScheduleManager = new GroupScheduleManager(groupScheduleRepository);
        UserScheduleManager userScheduleManager = new UserScheduleManager(userScheduleRepository);

        ScheduleManager scheduleManager = new ScheduleManager(userScheduleManager, groupScheduleManager);

        scheduleController = new ScheduleController(scheduleManager, userScheduleManager, groupScheduleManager);
        overlayHost = new StackPane(root);

        // Share the same authentication instance so database requests use the acess token from the signed in user.
        SupabaseAuthService supabaseAuth = new SupabaseAuthService();

        authService = supabaseAuth;
        SupabaseClient client = new SupabaseClient(supabaseAuth);

        UserRepository userRepository = new UserRepoAPI(client);
        userManager = new UserManager(userRepository);
        GroupRepository groupRepository = new GroupRepoAPI(client);
        groupManager = new GroupManager(groupRepository);
    }

    /**
     * Displays the sign in page and navigates to the home page on correct login
     */
    private static void showSignIn() {
        navigation.navigateTo(
            new SignInController(authService, Main::showHome)
        );
    }

    // Holds the user and groups loaded in the background 
    private record HomeData(User user, List<Group> groups) {}

    /**
     * Loads the autenticated user and thier groups from Supabase 
     * on a background thread to not lock up the application
     * @param session the session returned after sucessful authentication
     */
    // Used AI for help in running tasks on another thread
    private static void showHome(Session session) {
        overlayHost.setDisable(true);
        Task<HomeData> load = new Task<>() {
            @Override
            protected HomeData call() {
                User user = userManager.getOrCreateUser(
                    UUID.fromString(session.userId()), 
                    session.userEmail());

                var groups = List.copyOf(groupManager.getGroupsForUser(user).keySet());
                
                return new HomeData(user, groups);
            }
        };

        load.setOnSucceeded(event -> {
            // Prevent further user interaction while app is loading
            overlayHost.setDisable(false);
            HomeData data = load.getValue();

            for (Group group : data.groups()) {
                boardManager.createBoard(group.getGroupCode());
            }

            showHomeView(data.user(), data.groups());
        });

        load.setOnFailed(event -> {
            overlayHost.setDisable(false);
            var alert = new Alert(AlertType.ERROR);
            alert.setContentText("Could not load your account! Please try again.");
            alert.show();
        });

        Thread.startVirtualThread(load);
    }

    /**
     * Inits the home page and configures navigation for user profile and groups
     * @param loggedInUser the autenticated user
     * @param groups the groups the user belongs to
     */
    private static void showHomeView(User loggedInUser, List<Group> groups) {
        TaskDetailController taskDetailController = new TaskDetailController(taskManager, overlayHost,boardId -> groupManager.getGroup(boardManager.getBoardById(boardId).getGroupId()));
        
        // Used AI for help in creating this
        HomePageView homeView = new HomePageView(false);
        header.setOnProfile(() -> navigation.navigateTo(
                new ProfileController(loggedInUser, groupManager, userManager, () -> navigation.navigateTo(() -> homeView))));


        HomePageController home = new HomePageController(
            loggedInUser,
            groupManager,
            homeView,
            selectedGroup -> showGroup(
                    selectedGroup,
                    () -> navigation.navigateTo(() -> homeView)),
            boardManager,
            taskManager,
            taskDetailController,
            groups);
        header.setOnTitle(() -> navigation.navigateTo(home));
        navigation.navigateTo(home);

    }
    
    /**
     * Displays the selected group's page and configures navigation back to the previous view
     * @param group the group to display
     * @param onBack callback that is exectuted when the user navigates back
     */
    private static void showGroup(Group group, Runnable onBack) {
        var details = new TaskDetailController(taskManager, overlayHost, boardId -> groupManager.getGroup(boardManager.getBoardById(boardId).getGroupId()));

        var page = new GroupPageController(boardManager, taskManager, details, scheduleController);
        var groupView = page.createView(group, onBack);
        groupView.getStyleClass().add("board-background");
        navigation.navigateTo(page);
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
