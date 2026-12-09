package se.chalmers.group21.spa.view.enums;

/**
 * The tabs on a group's page. The order of the constants is the order of the tab buttons.
 * @author Thyra Öfverström
 */

public enum GroupTab {
    SCHEDULE("Schedule"),
    //FILES("Files"),
    TODOS("To do's");

    private final String label;

    GroupTab(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}