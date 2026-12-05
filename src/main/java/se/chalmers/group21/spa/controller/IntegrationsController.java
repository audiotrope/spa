package se.chalmers.group21.spa.controller;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import se.chalmers.group21.spa.service.AuthService;
import se.chalmers.group21.spa.service.Session;
import se.chalmers.group21.spa.view.IntegrationsView;
import se.chalmers.group21.spa.view.SignInView;
import java.util.function.Consumer;



public class IntegrationsController {
    private IntegrationsView integrationsView;

    private EventHandler<ActionEvent> cancelHandler = new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            integrationsView.createView(cancelHandler,timeEditHandler,icsHandler);
        }
    };

    private EventHandler<ActionEvent> icsHandler = new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            integrationsView.promptView(cancelHandler, "File Path...");
        }
    };

    private EventHandler<ActionEvent> timeEditHandler = new EventHandler<ActionEvent>() {
        @Override
        public void handle(ActionEvent event) {
            integrationsView.promptView(cancelHandler, "Subscription Link...");
        }
    };

    

    public IntegrationsController() {
        this.integrationsView = new IntegrationsView(cancelHandler,timeEditHandler,icsHandler);
    }

    public IntegrationsView getView() {
        return integrationsView;
    }

}