package se.chalmers.group21.spa.controller.schedule;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import se.chalmers.group21.spa.view.IntegrationsView;
import se.chalmers.group21.spa.view.schedule.IcsLoaderView;
import se.chalmers.group21.spa.model.schedule.ScheduleImport;
import se.chalmers.group21.spa.model.schedule.providers.IcsImporter;

public class IntegrationsController {
    private IcsLoaderView loaderView;
    private IntegrationsView integrationsView;
    private ScheduleImport importer = new IcsImporter();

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

    public IcsLoaderView getView() {
        return loaderView;
    }

}