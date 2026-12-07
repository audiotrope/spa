package se.chalmers.group21.spa.view.enums;

/**
 * Describes how urgent the deadline of a task is: no deadline, a deadline that is not close, a deadline within
 * three days, or a deadline that has passed. It is calculated by the controller from the task, and the view uses
 * it to choose the style of the deadline badge. It is defined in the view layer, so the views do not depend on
 * the model.
 * @author Thyra Öfverström
 */

public enum DeadlineState {
    NONE,
    NORMAL,
    SOON,
    OVERDUE
}