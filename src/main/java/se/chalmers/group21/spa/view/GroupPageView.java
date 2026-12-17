package se.chalmers.group21.spa.view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import se.chalmers.group21.spa.view.enums.GroupTab;
import se.chalmers.group21.spa.view.records.GroupPageViewModel;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * The structure of this file was originally created by AI as a mockup. It has afterwards been changed by me to fit
 * our application.
 * The page of a group: a back link, the name of the group, a row of tab buttons and an area that shows the content
 * of the selected tab. The view contains no logic. It tells its controller when a tab or the back link is pressed,
 * and the controller decides what to show by calling showTab.
 * @author Thyra Öfverström
 */
public class GroupPageView extends VBox {
    private final Map<GroupTab, Button> tabButtons = new EnumMap<>(GroupTab.class);
    private final StackPane contentArea = new StackPane();
    private final Button backButton = new Button("←  All Groups");
    private final Button addMemberButton = new Button("+ Add member");

    private Consumer<GroupTab> onTabSelected = tab -> { };

    public GroupPageView(GroupPageViewModel viewModel) {
        setSpacing(20);
        setPadding(new Insets(24, 56, 32, 56));

        backButton.getStyleClass().add("back-link");
        backButton.setMaxWidth(Region.USE_PREF_SIZE);
        addMemberButton.getStyleClass().add("button-secondary");
        addMemberButton.setMaxWidth(Region.USE_PREF_SIZE);

        Label title = new Label("Group: " + viewModel.groupName());
        title.getStyleClass().add("page-title");

        contentArea.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        getChildren().addAll(backButton, addMemberButton, title, createTabBar(), contentArea);
    }

    /**
     * Sets what happens when a user presses tab buttons
     * @param onTabSelected
     */
    public void setOnTabSelected(Consumer<GroupTab> onTabSelected) {
        this.onTabSelected = Objects.requireNonNull(onTabSelected);
    }

    /**
     * Sets what happens when a user presses back button
     * @param onBackClicked
     */
    public void setOnBackClicked(Runnable onBackClicked) {
        Objects.requireNonNull(onBackClicked);
        backButton.setOnAction(event -> onBackClicked.run());
    }

    /**
     * Sets what happens when a user presses the button to add a member
     * @param onAddMemberClicked
     */
    public void setOnAddMemberClicked(Runnable onAddMemberClicked) {
        Objects.requireNonNull(onAddMemberClicked);
        addMemberButton.setOnAction(event -> onAddMemberClicked.run());
    }

    /**
     * Markes a tab as selected and shows its content
     * @param selected
     * @param content
     */
    public void showTab(GroupTab selected, Node content) {
        tabButtons.forEach((tab, button) -> {
            button.getStyleClass().remove("tab-selected");
            if (tab == selected) {
                button.getStyleClass().add("tab-selected");
            }
        });
        contentArea.getChildren().setAll(content);
    }

    /**
     * Creates the bar of tabs, one button for each tab
     * @return HBox
     */
    private HBox createTabBar() {
        HBox bar = new HBox(12);
        for (GroupTab tab : GroupTab.values()) {
            Button button = new Button(tab.getLabel());
            button.getStyleClass().add("tab-button");
            button.setOnAction(event -> onTabSelected.accept(tab));
            tabButtons.put(tab, button);
            bar.getChildren().add(button);
        }
        return bar;
    }
}
