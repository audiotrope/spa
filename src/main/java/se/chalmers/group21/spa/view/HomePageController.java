package se.chalmers.group21.spa.view;

import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.User.User;

import java.util.Map;
import java.util.function.Consumer;

public class HomePageController implements se.chalmers.group21.spa.controller.Controller {
    private final User user;
    private final GroupManager manager;
    private final HomePageView view;
    private final Consumer<Group> onGoTo;
    public HomePageController(User user, GroupManager manager, HomePageView view, Consumer<Group> onGoTo){
        this.user = user;
        this.manager = manager;
        this.view = view;
        this.onGoTo = onGoTo;

        view.getCreateGroup().setOnAction(e -> System.out.println("Create group(TODO)"));
        updateView();
    }

    public void updateView(){
        view.clearGroups();
        for(Group group : manager.getGroupsForUser(user).keySet()){
            view.addGroupRow(group.getGroupName(), () -> onGoTo.accept(group));
        }

    }
    @Override
    public HomePageView getView() {
        return view;
    }

}
