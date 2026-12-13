package se.chalmers.group21.spa.controller;

import java.util.List;
import java.util.UUID;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.controller.ProfilePageControllers.ProfileController;
import se.chalmers.group21.spa.controller.kanbanController.TaskDetailController;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.model.managerKanban.BoardManager;
import se.chalmers.group21.spa.model.managerKanban.TaskManager;
import se.chalmers.group21.spa.service.AuthService;
import se.chalmers.group21.spa.service.Session;
import se.chalmers.group21.spa.view.HeaderView;
import se.chalmers.group21.spa.view.HomePageView;
import javafx.concurrent.Task;
import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.view.HeaderView;

public class AppController {
    private final NavigationController navigation;
    private final AuthService authService;
    private final BoardManager boardManager;
    private final TaskManager taskManager;
    private final ScheduleController scheduleController;
    private final UserManager userManager;
    private final GroupManager groupManager;
    private final HeaderView header;
    private final StackPane overlayHost;

    public AppController(
            NavigationController navigation,
            AuthService authService,
            BoardManager boardManager,
            TaskManager taskManager,
            ScheduleController scheduleController,
            UserManager userManager,
            GroupManager groupManager,
            HeaderView header,
            StackPane overlayHost) {
        this.navigation = navigation;
        this.authService = authService;
        this.boardManager = boardManager;
        this.taskManager = taskManager;
        this.scheduleController = scheduleController;
        this.userManager = userManager;
        this.groupManager = groupManager;
        this.header = header;
        this.overlayHost = overlayHost;
    }

    public void start() {
        showSignIn();
    }

    /**
     * Displays the sign in page and navigates to the home page on correct login
     */
    private void showSignIn() {
        navigation.navigateTo(
                new SignInController(authService, this::showHome));
    }

    // Holds the user and groups loaded in the background
    private record HomeData(User user, List<Group> groups) {
    }

    /**
     * Loads the autenticated user and thier groups from Supabase
     * on a background thread to not lock up the application
     * 
     * @param session the session returned after sucessful authentication
     */
    // Used AI for help in running tasks on another thread
    private void showHome(Session session) {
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
     * 
     * @param loggedInUser the autenticated user
     * @param groups       the groups the user belongs to
     */
    private void showHomeView(User loggedInUser, List<Group> groups) {
        TaskDetailController taskDetailController = new TaskDetailController(taskManager, overlayHost,
                boardId -> groupManager.getGroup(boardManager.getBoardById(boardId).getGroupId()));

        // Used AI for help in creating this
        HomePageView homeView = new HomePageView(false);
        header.setOnProfile(() -> navigation.navigateTo(
                new ProfileController(loggedInUser, groupManager, userManager,
                        () -> navigation.navigateTo(() -> homeView))));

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
     * Displays the selected group's page and configures navigation back to the
     * previous view
     * 
     * @param group  the group to display
     * @param onBack callback that is exectuted when the user navigates back
     */
    private void showGroup(Group group, Runnable onBack) {
        var details = new TaskDetailController(taskManager, overlayHost,
                boardId -> groupManager.getGroup(boardManager.getBoardById(boardId).getGroupId()));

        var page = new GroupPageController(boardManager, taskManager, details, scheduleController);
        var groupView = page.createView(group, onBack);
        groupView.getStyleClass().add("board-background");
        navigation.navigateTo(page);
    }

}
