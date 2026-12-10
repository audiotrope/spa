package se.chalmers.group21.spa;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.*;
import se.chalmers.group21.spa.model.Database.SupabaseClient;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.GroupRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.UserRepoAPI;
import se.chalmers.group21.spa.service.*;
import se.chalmers.group21.spa.view.AddMemberDetailView;
import se.chalmers.group21.spa.view.HomePageView;
import se.chalmers.group21.spa.controller.ProfilePageControllers.ProfileController;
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
    public static void main(String[] args) {
        Platform.startup(Main::show);
    }

    private static void show() {


        BorderPane root = new BorderPane();
        HeaderView header = new HeaderView();
        root.setTop(header);

        NavigationController navigation = new NavigationController(root);

        TaskRepository taskRepository = new InMemoryTask();
        BoardRepository boardRepository = new InMemoryBoard();
        BoardManager boardManager = new BoardManager(taskRepository, boardRepository);
        TaskManager taskManager = new TaskManager(taskRepository, boardRepository);
        GroupScheduleManager scheduleManager = new GroupScheduleManager();
        StackPane overlayHost = new StackPane(root);

        SupabaseAuthService authService = new SupabaseAuthService();
        SupabaseClient client = new SupabaseClient(authService);

        UserRepository userRepository = new UserRepoAPI(client);
        UserManager userManager = new UserManager(userRepository);
        GroupRepository groupRepository = new GroupRepoAPI(client);
        GroupManager groupManager = new GroupManager(groupRepository);



        navigation.navigateTo(new SignInController(authService, session -> {
            // TODO: This needs to be cleaned up!
            User loggedInUser = userManager.getOrCreateUser(UUID.fromString(session.userId()), session.userEmail());
            UUID loggedInUserID = loggedInUser.getUserId();
            for(Group group : groupManager.getGroupsForUser(loggedInUser).keySet()){
                boardManager.createBoard(group.getGroupCode());
            }
            TaskDetailController taskDetailController = new TaskDetailController(taskManager, overlayHost,boardId -> groupManager.getGroup(boardManager.getBoardById(boardId).getGroupId()));
            AddMemberDetailController addMemberDetailController = new AddMemberDetailController(userManager,groupManager, overlayHost);

            // Used AI for help in creating this
            HomePageView homeView = new HomePageView(false);
            header.setOnProfile(() -> navigation.navigateTo(
                    new ProfileController(loggedInUser, groupManager, userManager, () -> navigation.navigateTo(() -> homeView))));

            HomePageController home = new HomePageController(
                    loggedInUser, groupManager, homeView, selectedGroup -> {
                var details = new TaskDetailController(taskManager, overlayHost,
                        boardId -> groupManager.getGroup(boardManager.getBoardById(boardId).getGroupId()));
                var page = new GroupPageController(boardManager, taskManager, details, scheduleManager);
                var groupView = page.createView(selectedGroup,
                        () -> navigation.navigateTo(() -> homeView), () -> addMemberDetailController.add(selectedGroup, loggedInUserID));
                groupView.getStyleClass().add("board-background");
                navigation.navigateTo(page);

            }, boardManager, taskManager, taskDetailController);
            header.setOnTitle(() -> navigation.navigateTo(home));
            navigation.navigateTo(home);
        }));

        Stage stage = new Stage();
        stage.setTitle("Sign-in preview");
        Scene scene = new Scene(overlayHost, 1000, 620);
        scene.getStylesheets().add(
                Main.class.getResource("/view/taskboard.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }
}
