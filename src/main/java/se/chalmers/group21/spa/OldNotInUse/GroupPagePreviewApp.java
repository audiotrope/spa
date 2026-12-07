/*package se.chalmers.group21.spa;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import se.chalmers.group21.spa.controller.*;
import se.chalmers.group21.spa.controller.kanbanController.TaskDetailController;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.Interfaces.BoardRepository;
import se.chalmers.group21.spa.model.Interfaces.TaskRepository;
import se.chalmers.group21.spa.model.ManagerTodo.BoardManager;
import se.chalmers.group21.spa.model.ManagerTodo.TaskManager;
import se.chalmers.group21.spa.model.Memory.InMemoryBoard;
import se.chalmers.group21.spa.model.Memory.InMemoryTask;
import se.chalmers.group21.spa.model.ScheduleManagers.GroupScheduleManager;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.entities.Board;
import se.chalmers.group21.spa.model.entities.TaskList;
import se.chalmers.group21.spa.model.schedule.GroupSchedule;
import java.time.DayOfWeek;
import java.util.ArrayList;
import se.chalmers.group21.spa.model.schedule.Event;
import se.chalmers.group21.spa.model.schedule.UserSchedule;
import se.chalmers.group21.spa.view.GroupPageView;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

public class GroupPagePreviewApp extends Application {

        @Override
        public void start(Stage stage) {
                TaskRepository taskRepository = new InMemoryTask();
                BoardRepository boardRepository = new InMemoryBoard();
                TaskManager taskManager = new TaskManager(taskRepository, boardRepository);
                BoardManager boardManager = new BoardManager(taskRepository, boardRepository);
                GroupScheduleManager scheduleManager = new GroupScheduleManager();

                User creator = new User("Thyra");
                Group group = new Group("Data structure", creator);
                group.addMember(new User("Calle"));

                LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);

                UserSchedule creatorSchedule = new UserSchedule(creator.getUserId());
                creatorSchedule.addEvent(
                                new Event(monday.atTime(9, 0), monday.atTime(11, 0), "Föreläsning", "Plugg",
                                                new ArrayList<>()));
                creatorSchedule.addEvent(
                                new Event(monday.plusDays(1).atTime(13, 0), monday.plusDays(1).atTime(15, 0), "Labb",
                                                "Plugg", new ArrayList<>()));
                creatorSchedule.addEvent(
                                new Event(monday.plusDays(3).atTime(8, 0), monday.plusDays(3).atTime(10, 0), "Gym",
                                                "Träning", new ArrayList<>()));

                ArrayList<ArrayList<Event>> memberSchedules = new ArrayList<>();
                memberSchedules.add(creatorSchedule.getSchedule());

                GroupSchedule groupSchedule = new GroupSchedule(group.getGroupCode(), memberSchedules);

                scheduleManager.addGroupSchedule(groupSchedule);

                Board board = boardManager.createBoard(group.getGroupCode());
                List<TaskList> lists = boardManager.getTaskLists(board.getId());
                taskManager.createGroupTask("Write report intro", "Draft the introduction for the report",
                                LocalDate.now().plusDays(2), board.getId(), lists.get(0).getId(),
                                Set.of(creator.getUserId()));
                taskManager.createGroupTask("Prepare slides", null,
                                LocalDate.now().plusDays(10), board.getId(), lists.get(1).getId(), null);

                StackPane overlayHost = new StackPane();
                TaskDetailController detailController = new TaskDetailController(taskManager, overlayHost,
                                boardId -> group);
                GroupPageController pageController = new GroupPageController(boardManager, taskManager,
                                detailController, scheduleManager);
                GroupPageView page = pageController.createView(group, () -> System.out.println("Back to all groups"));

                page.getStyleClass().add("board-background");
                overlayHost.getChildren().add(page);

                Scene scene = new Scene(overlayHost, 1400, 900);
                scene.getStylesheets().add(getClass().getResource("/view/taskboard.css").toExternalForm());
                stage.setTitle("Group page preview");
                stage.setScene(scene);
                stage.show();
        }

        public static void main(String[] args) {
                launch(args);
        }
}
*/