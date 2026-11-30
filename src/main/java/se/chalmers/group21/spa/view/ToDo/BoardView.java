package se.chalmers.group21.spa.view.ToDo;

import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;

import java.util.List;

public class BoardView extends GridPane {
    private static final int MAX_LISTS = 4;
    private static final double[] COLUMN_WIDTHS = {36, 36, 28};   // percent of the width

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

    public void setLists(List<TaskListView> lists) {
        if (lists.size() > MAX_LISTS) {
            throw new IllegalArgumentException("The board layout supports at most " + MAX_LISTS + " lists");
        }
        getChildren().clear();
        for (int i = 0; i < lists.size(); i++) {
            place(lists.get(i), i);
        }
    }

    private void place(TaskListView list, int index) {
        if (index < 2) {
            add(list, index, 0, 1, 2);
        } else {
            add(list, 2, index - 2);
        }
    }
}