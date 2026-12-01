package se.chalmers.group21.spa.controller;


import javafx.scene.Node;
import se.chalmers.group21.spa.view.HomePageView;

public class HomePageController implements Controller {
    private final HomePageView homePageView = new HomePageView();

    public HomePageController() {
    }


    @Override
    public Node getView() {
        return homePageView;
    }
}
