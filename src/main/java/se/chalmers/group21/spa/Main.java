package se.chalmers.group21.spa;

import javafx.application.Platform;
import javafx.scene.Scene;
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
import se.chalmers.group21.spa.model.memory.InMemoryUserRepository;
import se.chalmers.group21.spa.model.ScheduleManagers.GroupScheduleManager;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.view.HeaderView;

import java.time.Instant;
import java.util.UUID;

public class Main {
    private static NavigationController navigation;
    private static AuthService authService;
    private static HeaderView header;
    private static StackPane overlayHost;
    private static BoardManager boardManager;
    private static TaskManager taskManager;
    private static GroupScheduleManager scheduleManager;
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
        scheduleManager = new GroupScheduleManager();
        overlayHost = new StackPane(root);

        SupabaseAuthService supabaseAuth = new SupabaseAuthService();

        authService = supabaseAuth;
        SupabaseClient client = new SupabaseClient(supabaseAuth);

        UserRepository userRepository = new UserRepoAPI(client);
        userManager = new UserManager(userRepository);
        GroupRepository groupRepository = new GroupRepoAPI(client);
        groupManager = new GroupManager(groupRepository);
    }

    private static void showSignIn() {
        navigation.navigateTo(
            new SignInController(authService, Main::showHome)
        );
    }

    private static void showHome(Session session) {
        User loggedInUser = userManager.getOrCreateUser(UUID.fromString(session.userId()), session.userEmail());
        for(Group group : groupManager.getGroupsForUser(loggedInUser).keySet()){
            boardManager.createBoard(group.getGroupCode());
        }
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
            taskDetailController);
        header.setOnTitle(() -> navigation.navigateTo(home));
        navigation.navigateTo(home);

    }
    
    private static void showGroup(Group group, Runnable onBack) {
        var details = new TaskDetailController(taskManager, overlayHost, boardId -> groupManager.getGroup(boardManager.getBoardByGroupId(boardId).getGroupId()));

        var page = new GroupPageController(boardManager, taskManager, details, scheduleManager);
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
