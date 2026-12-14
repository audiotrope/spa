package se.chalmers.group21.spa.controller;

import javafx.scene.control.TextInputDialog;
import se.chalmers.group21.spa.controller.kanbanController.PersonalTasksController;
import se.chalmers.group21.spa.controller.kanbanController.TaskDetailController;
import se.chalmers.group21.spa.controller.kanbanController.TaskListController;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.managerKanban.BoardManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.managerKanban.TaskManager;
import se.chalmers.group21.spa.view.HomePageView;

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
    private TaskManager taskManager;

    public HomePageController(User user, GroupManager groupManager, HomePageView view, Consumer<Group> onGoTo, BoardManager boardManager, TaskManager taskManager, TaskDetailController taskDetailController){
        this.user = user;
        this.groupManager = groupManager;
        this.view = view;
        this.onGoTo = onGoTo;
        this.boardManager = boardManager;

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

            input.showAndWait().ifPresent(name ->{
                String groupname = name.trim();
                if (groupname.isEmpty()) {
                    return;
                }
                Group group = groupManager.createGroup(groupname, user);
                boardManager.createBoard(group.getGroupCode());

                updateView();

                });
        });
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
