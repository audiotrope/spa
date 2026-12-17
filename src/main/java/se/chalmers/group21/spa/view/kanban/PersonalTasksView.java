package se.chalmers.group21.spa.view.kanban;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import java.util.List;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Displays the status columns of a user's personal task overview next to each other, sharing the width equally.
 * The view only receives ready-made TaskListViews, so it knows nothing about tasks.
 * @author Thyra Öfverström
 */
public class PersonalTasksView extends HBox {

    public PersonalTasksView() {
        setSpacing(20);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
    }

    /**
     * Sets which columns the personal task overview should have
     * @param columns
     */
    public void setColumns(List<TaskListView> columns) {
        for (TaskListView column : columns) {
            column.setPrefWidth(300);
            HBox.setHgrow(column, Priority.ALWAYS);
        }
        getChildren().setAll(columns);
    }
}
