package se.chalmers.group21.spa.controller;

import javafx.scene.layout.StackPane;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Group.GroupManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.User.UserManager;
import se.chalmers.group21.spa.model.managerKanban.TaskManager;
import se.chalmers.group21.spa.model.entities.Task;
import se.chalmers.group21.spa.model.entities.TaskAssignment;
import se.chalmers.group21.spa.model.enums.TaskType;
import se.chalmers.group21.spa.view.AddMemberDetailView;
import se.chalmers.group21.spa.view.AddMemberDetailViewModel;
import se.chalmers.group21.spa.view.kanban.AssigneeOption;
import se.chalmers.group21.spa.view.kanban.TaskDetailResult;
import se.chalmers.group21.spa.view.kanban.TaskDetailView;
import se.chalmers.group21.spa.view.kanban.TaskDetailViewModel;

import java.sql.SQLException;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * @author Thyra Öfverström
 */
public class AddMemberDetailController{
    private final GroupManager groupManager;
    private final UserManager userManager;
    private final StackPane overlayHost;

    public AddMemberDetailController(UserManager userManager, GroupManager groupManager, StackPane overlayHost) {
        this.userManager = userManager;
        this.groupManager = groupManager;
        this.overlayHost = overlayHost;
    }

    /*public void open(Group group) {
        AddMemberDetailView view = new AddMemberDetailView(new AddMemberDetailViewModel(group.getGroupName()));
        view.setOnAdd(username -> add(group, username));
        view.showIn(overlayHost);
    }*/

    public Optional<String> add(Group group, UUID id) {
        try {
            User user = userManager.getUser(id);
            groupManager.joinGroup(group.getGroupCode(), user);
            return Optional.empty();
        } catch (IllegalArgumentException | IllegalStateException | SQLException e) {
            return Optional.of(e.getMessage());
        }
    }



    /*private void updateAssignments(UUID taskId, Set<UUID> selected) {
        Set<UUID> current = assignedIds(taskManager.getTaskById(taskId));
        for (UUID userId : selected) {
            if (!current.contains(userId)) {
                taskManager.assignUser(taskId, userId);
            }
        }
        for (UUID userId : current) {
            if (!selected.contains(userId)) {
                taskManager.unassignUser(taskId, userId);
            }
        }
    }*/

    private Set<UUID> assignedIds(Task task) {
        return task.getAssignments().stream()
                .map(TaskAssignment::getUserId)
                .collect(Collectors.toSet());
    }

    private List<AssigneeOption> assigneeOptions(Group group, Set<UUID> assigned) {
        return group.getMembers().keySet().stream()
                .map(user -> new AssigneeOption(user.getUserId(), user.getUsername(), assigned.contains(user.getUserId())))
                .sorted(Comparator.comparing(AssigneeOption::name))
                .toList();
    }
}

