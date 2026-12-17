package se.chalmers.group21.spa.view.kanban;

import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;

import java.util.List;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * Displays the four task lists of a board in the layout of the design: the first two lists are full-height
 * columns, and the third and fourth are stacked on top of each other in the last column. The view only receives
 * ready-made TaskListViews, so it knows nothing about boards or tasks. The layout is made for exactly four lists,
 * since users cannot add more.
 * @author Thyra Öfverström
 */

public class BoardView extends GridPane {
    private static final int MAX_LISTS = 4;
    private static final double[] COLUMN_WIDTHS = {36, 36, 28};

    public BoardView() {
        setHgap(20);
        setVgap(20);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        for (double width : COLUMN_WIDTHS) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(width);
            getColumnConstraints().add(column);
        }
        for (int i = 0; i < 2; i++) {
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(50);
            getRowConstraints().add(row);
        }
    }

    /**
     * Sets the lists of the board in the view
     * @param lists
     */
    public void setLists(List<TaskListView> lists) {
        if (lists.size() > MAX_LISTS) {
            throw new IllegalArgumentException("The board layout supports at most " + MAX_LISTS + " lists");
        }
        getChildren().clear();
        for (int i = 0; i < lists.size(); i++) {
            place(lists.get(i), i);
        }
    }

    /**
     * Places the lists in the right places
     * @param list
     * @param index
     */
    private void place(TaskListView list, int index) {
        if (index < 2) {
            add(list, index, 0, 1, 2);
        } else {
            add(list, 2, index - 2);
        }
    }
}