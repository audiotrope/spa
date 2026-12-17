package se.chalmers.group21.spa.controller;

import javafx.scene.Node;
import javafx.scene.layout.Region;
import se.chalmers.group21.spa.controller.kanban.BoardController;
import se.chalmers.group21.spa.controller.kanban.TaskDetailController;
import se.chalmers.group21.spa.controller.schedule.ScheduleController;
import se.chalmers.group21.spa.model.group.Group;
import se.chalmers.group21.spa.model.kanban.manager.BoardManager;
import se.chalmers.group21.spa.model.kanban.manager.TaskManager;
import se.chalmers.group21.spa.model.kanban.entities.Board;
import se.chalmers.group21.spa.view.GroupPageView;
import se.chalmers.group21.spa.view.records.GroupPageViewModel;
import se.chalmers.group21.spa.view.SectionView;
import se.chalmers.group21.spa.view.enums.GroupTab;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * The structure of this file was originally created by AI as a mockup. It has
 * afterwards been changed by me to fit
 * our application.
 * Controller for the page of a group. It builds the page and decides what each
 * tab shows: the To do's tab shows
 * the board of the group, the Schedule tab shows the group's schedule, and the
 * other tabs show a placeholder.
 * Other code can add content to a tab with registerTab, so a new tab does not
 * require any change here except that it needs to have a section. The back
 * link is handled by whoever creates the page, through a callback.
 * The controller also has a button for adding a member into a group.
 *
 * @author Thyra Öfverström
 */
public class GroupPageController implements Controller {
    private final BoardManager boardManager;
    private final TaskManager taskManager;
    private final TaskDetailController taskDetailController;
    private final ScheduleController scheduleController;
    private final Map<GroupTab, Function<Group, Node>> tabContent = new EnumMap<>(GroupTab.class);
    private GroupPageView view;
    private final AddMemberDetailController addMemberController;

    public GroupPageController(BoardManager boardManager, TaskManager taskManager,
            TaskDetailController taskDetailController, ScheduleController scheduleController,
            AddMemberDetailController addMemberDetailController) {
        this.boardManager = boardManager;
        this.taskManager = taskManager;
        this.taskDetailController = taskDetailController;
        this.scheduleController = scheduleController;
        this.view = null;
        this.addMemberController = addMemberDetailController;
        registerTab(GroupTab.TODOS, this::createTodoSection);
        registerTab(GroupTab.SCHEDULE, this::createScheduleSection);
        registerTab(GroupTab.FILES, group -> placeholder("Files"));
    }

    /**
     * Sets the content of each tab
     * @param tab
     * @param content
     */
    public void registerTab(GroupTab tab, Function<Group, Node> content) {
        tabContent.put(tab, content);
    }

    /**
     * Creates the GroupPageView
     * @param group
     * @param onBackClicked
     * @return GroupPageView
     */
    public GroupPageView createView(Group group, Runnable onBackClicked) {
        view = new GroupPageView(new GroupPageViewModel(group.getGroupName()));
        view.setOnTabSelected(tab -> show(view, tab, group));
        view.setOnBackClicked(onBackClicked);
        view.setOnAddMemberClicked(() -> addMemberController.open(group));
        show(view, GroupTab.TODOS, group);
        return view;
    }

    /**
     * Shows the right tab, when the user go into a group the Kanban section will be shown
     * @param view
     * @param tab
     * @param group
     */
    private void show(GroupPageView view, GroupTab tab, Group group) {
        view.showTab(tab, tabContent.get(tab).apply(group));
    }

    /**
     * Creates the Kanban board
     * @param group
     * @return Node
     */
    private Node createTodoSection(Group group) {
        Board board = boardManager.getBoardByGroupId(group.getGroupCode());
        BoardController boardController = new BoardController(boardManager, taskManager, taskDetailController,
                board.getId());
        return new SectionView("To do's", "Here can you see all the To do's for the group", boardController.getView());
    }

    /**
     * Creates the schedule section
     * @param group
     * @return Node
     */
    private Node createScheduleSection(Group group) {
        return scheduleController.createGroupScheduleSection(group);
    }

    /**
     * Used for the Files that are not implemented yet
     * @param title
     * @return Node
     */
    private Node placeholder(String title) {
        return new SectionView(title, "Coming soon", new Region());
    }

    /**
     * Returns the view as a node
     * @return Node
     */
    @Override
    public Node getView() {
        return view;
    }
}