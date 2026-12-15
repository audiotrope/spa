package se.chalmers.group21.spa.controller;

import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import se.chalmers.group21.spa.controller.kanban.PersonalTasksController;
import se.chalmers.group21.spa.controller.kanban.TaskDetailController;
import se.chalmers.group21.spa.model.group.Group;
import se.chalmers.group21.spa.model.group.GroupManager;
import se.chalmers.group21.spa.model.kanban.manager.BoardManager;
import se.chalmers.group21.spa.model.user.User;
import se.chalmers.group21.spa.model.kanban.manager.TaskManager;
import se.chalmers.group21.spa.view.HomePageView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * This controller handels the connection between the home page view and controls what is shown.
 * The users groups is displayed using the group manager.
 *
 * @author Carl Juréus
 */

public class HomePageController implements Controller {
    private final User user;
    private final GroupManager groupManager;
    private final BoardManager boardManager;
    private final HomePageView view;
    private final Consumer<Group> onGoTo;
    private PersonalTasksController personalTaskController;
    private final List<Group> groups;

    public HomePageController(User user, GroupManager groupManager, HomePageView view, Consumer<Group> onGoTo, BoardManager boardManager, TaskManager taskManager, TaskDetailController taskDetailController, List<Group> groups){
        this.user = user;
        this.groupManager = groupManager;
        this.view = view;
        this.onGoTo = onGoTo;
        this.boardManager = boardManager;
        this.groups = new ArrayList<>(groups);

        personalTaskController = new PersonalTasksController(
                taskManager,
                taskDetailController,
                user.getUserId()
        );

        view.setPersonalTasksView(personalTaskController.getView());


        view.getCreateGroup().setOnAction(e -> {
            TextInputDialog input = new TextInputDialog();
            input.setTitle("Create group");
            input.setContentText("My group");

            input.initOwner(
                view.getCreateGroup().getScene().getWindow()
            );

            input.showAndWait().map(String::trim)
                    .filter(name -> !name.isEmpty())
                    .ifPresent(this::createGroup);
        });
        view.getUpdateButton().setOnAction(e -> {
            System.out.println("hej");
            updateView();
        });
        updateView();
    }



    private void createGroup(String name) {
        Task<Group> request = new Task<>() {
            @Override
            protected Group call() {
                return groupManager.createGroup(name, user);
            }
        };

        view.getCreateGroup().setDisable(true);
        request.setOnSucceeded(event -> {
            view.getCreateGroup().setDisable(false);
            Group group = request.getValue();
            boardManager.createBoard(group.getGroupCode());
            groups.add(group);
            updateView();
        });
        request.setOnFailed(event -> {
            view.getCreateGroup().setDisable(false);
            new Alert(Alert.AlertType.ERROR, "Could not create the group.").show();
        });
        Thread.startVirtualThread(request);
        updateView();
    }

    public void updateView(){
        view.clearGroups();
        for(Group group : groupManager.getGroupsForUser(user).keySet()){
            view.addGroupRow(group.getGroupName(), () -> onGoTo.accept(group));
            personalTaskController.refresh();
            view.setPersonalTasksView(personalTaskController.getView());
        }

    }
    @Override
    public HomePageView getView() {
        return view;
    }

}
