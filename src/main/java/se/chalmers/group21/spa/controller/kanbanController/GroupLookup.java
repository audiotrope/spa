package se.chalmers.group21.spa.controller.kanbanController;

import se.chalmers.group21.spa.model.Group.Group;

import java.util.UUID;

/**
 * Finds the group that owns a board. It lets TaskDetailController work for tasks from any group, without knowing
 * how groups are stored.
 * @author Thyra Öfverström
 */
@FunctionalInterface
public interface GroupLookup {
    Group forBoard(UUID boardId);
}