package se.chalmers.group21.spa;


import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.HomePageController;
import se.chalmers.group21.spa.controller.NavigationController;
import se.chalmers.group21.spa.controller.ProfilePageControllers.GroupDetailsController;
import se.chalmers.group21.spa.controller.SignInController;
import se.chalmers.group21.spa.model.Database.SupabaseClient;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Interfaces.GroupRepository;
import se.chalmers.group21.spa.model.Interfaces.UserRepository;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.GroupRepoAPI;
import se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC.UserRepoAPI;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.service.AuthService;
import se.chalmers.group21.spa.service.Session;
import se.chalmers.group21.spa.service.SignInException;
import se.chalmers.group21.spa.view.HeaderView;
import se.chalmers.group21.spa.view.HomePageView;
import se.chalmers.group21.spa.view.ScheduleView;

import java.time.Instant;
import java.util.UUID;



public class Main {
    public static void main(String[] args) {
        Platform.startup(Main::show);
    }

    private static void show() {
        AuthService demoAuth = (email, password) -> {
            if (!email.equals("demo@example.com") || !password.equals("demo")) {
                throw new SignInException(400);
            }
            return new Session("demo-access", "demo-refresh", "demo-user",
                    email, Instant.now().plusSeconds(3600));
        };

        BorderPane root = new BorderPane();
        root.setTop(new HeaderView());

        NavigationController navigation = new NavigationController(root);

        navigation.navigateTo(new SignInController(demoAuth, session -> {
            navigation.navigateTo(new HomePageController());
        }));

        Stage stage = new Stage();
        stage.setTitle("Sign-in preview");
        stage.setScene(new Scene(root, 1000, 620));
        stage.show();
    }
}
