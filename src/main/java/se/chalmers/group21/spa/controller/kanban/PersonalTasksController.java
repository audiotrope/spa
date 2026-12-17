package se.chalmers.group21.spa.controller.kanban;

import se.chalmers.group21.spa.controller.Controller;
import se.chalmers.group21.spa.model.kanban.manager.TaskManager;
import se.chalmers.group21.spa.model.kanban.enums.Status;
import se.chalmers.group21.spa.view.kanban.PersonalTasksView;
import se.chalmers.group21.spa.view.kanban.records.TaskListViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Controller for a user's personal overview. It shows all personal tasks and all group tasks the user is assigned
 * to, in all groups, in one column per status. The columns are TaskListControllers, which are reused with a
 * different supplier of tasks. The overview is read-only: tasks cannot be added or moved between the columns.
 * @author Thyra Öfverström
 */
public class PersonalTasksController implements Controller {
    private final PersonalTasksView view = new PersonalTasksView();
    private final List<TaskListController> columns = new ArrayList<>();

    public PersonalTasksController(TaskManager taskManager, TaskDetailController taskDetailController, UUID userId) {
        addColumn(taskManager, taskDetailController, userId, "To do", 1, Status.TODO);
        addColumn(taskManager, taskDetailController, userId, "Doing", 0, Status.DOING);
        addColumn(taskManager, taskDetailController, userId, "Done", 2, Status.DONE);
        view.setColumns(columns.stream().map(TaskListController::getView).toList());
    }

    /**
     * Adds columns that the personal tasks are in, these are created in the PersonalTasksControllers constructor.
     * It creates a column for "To do", "Doing" and "Done".
     * @param taskManager
     * @param taskDetailController
     * @param userId
     * @param title
     * @param colour
     * @param status
     */
    private void addColumn(TaskManager taskManager, TaskDetailController taskDetailController, UUID userId,
                           String title, int colour, Status status) {
        columns.add(new TaskListController(taskDetailController, new TaskListViewModel(title, colour),
                () -> taskManager.getPersonalTasks(userId, status)));
    }

    /**
     * Returns the personaltasks view
     * @return PersonalTasksView
     */
    @Override
    public PersonalTasksView getView() {
        return view;
    }

    /**
     * Refresh the view when it has updated
     */
    public void refresh() {
        columns.forEach(TaskListController::refresh);
    }
}