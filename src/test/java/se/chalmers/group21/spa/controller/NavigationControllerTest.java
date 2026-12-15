package se.chalmers.group21.spa.controller;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class NavigationControllerTest {
    private NavigationController navigation;
    private BorderPane root;

    @BeforeEach
    void setUp() {
        root = new BorderPane();
        navigation = new NavigationController(root);
    }

    @Test
    void hasNoControllerInitially() {
        assertNull(navigation.getCurrentController());
    }

    @Test
    void navigateToUpdatesController() {
        VBox view = new VBox();

        Controller controller = () -> view;

        navigation.navigateTo(controller);

        assertSame(controller, navigation.getCurrentController());
    }

    @Test
    void navigateToDisplaysCorrectView() {
        VBox view = new VBox();

        navigation.navigateTo(() -> view);

        assertSame(view, root.getCenter());
    } 
}
