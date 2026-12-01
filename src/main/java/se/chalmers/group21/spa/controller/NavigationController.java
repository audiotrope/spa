package se.chalmers.group21.spa.controller;

import javafx.scene.layout.BorderPane;

public class NavigationController {
    private final BorderPane root;
    private Controller currentController;

    public NavigationController(BorderPane root) {
        this.root = root;
    }

    public void navigateTo(Controller controller) {
        currentController = controller;
        root.setCenter(controller.getView());
    }

    public Controller getCurrentController() {
        return currentController;
    }

}
