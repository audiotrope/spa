package se.chalmers.group21.spa.model.kanban.manager;

import se.chalmers.group21.spa.model.kanban.repositorys.BoardRepository;
import se.chalmers.group21.spa.model.kanban.repositorys.TaskRepository;
import se.chalmers.group21.spa.model.kanban.entities.Board;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.model.kanban.entities.TaskList;
import se.chalmers.group21.spa.model.kanban.enums.Status;

import java.util.List;
import java.util.UUID;

/**
 * Handles the board related use cases of the application. It creates and retrieves the board of a group, which
 * starts with four default lists, and it creates, deletes, renames and reorders task lists. It also moves a task
 * to another list, which gives the task the status of the list. The board and task repositories are used to
 * access stored data.
 *
 * Methods genereated by AI: createBoard(UUID groupId), createTaskList(UUID boardId, String title),
 * deleteTaskList(UUID boardId, TaskList taskList), renameTaskList(UUID boardId, TaskList wantedTaskList, String title),
 * moveTask(UUID boardId, UUID taskId, UUID taskListId), getBoardById(UUID boardId),
 * getBoardByGroupId(UUID groupId)
 * @author Thyra Öfverström
 */

public class BoardManager {
    private final BoardRepository boardRepository;
    private final TaskRepository taskRepository;

    public BoardManager(TaskRepository taskRepository,BoardRepository boardRepository){
        this.taskRepository = taskRepository;
        this.boardRepository = boardRepository;
    }

    /**
     * Creates a board with the right group id
     * @param groupId
     * @return Board
     */
    //AI
    public Board createBoard(UUID groupId) {
        if (boardRepository.findByGroupId(groupId).isPresent()) {
            throw new IllegalArgumentException(
                    "Group already has a board");
        }
        return saveNewBoard(groupId);
    }

    /**
     * Gets the board for a group or creates one if there are no board
     * @param groupId
     * @return Board
     */
    public Board getOrCreateBoard(UUID groupId) {
        return boardRepository.findByGroupId(groupId).orElseGet(() -> saveNewBoard(groupId));
    }

    /**
     * Saves a new creates board for the right group
     * @param groupId
     * @return Board
     */
    private Board saveNewBoard(UUID groupId) {
        Board board = Board.create(groupId);
        boardRepository.save(board);
        return board;
    }

    /**
     * Move a task to another list in the board
     * @param boardId
     * @param taskId
     * @param taskListId
     */
    //AI
    public void moveTask(UUID boardId, UUID taskId, UUID taskListId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Board not found"));
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found"));
        board.moveTask(task, taskListId);
        taskRepository.save(task);
    }

    /**
     * Get the task lists that belongs to a board
     * @param boardId
     * @return List<TaskList>
     */
    public List<TaskList> getTaskLists(UUID boardId) {
        Board board = getBoardById(boardId);
        return List.copyOf(board.getTaskLists());
    }

    /**
     * Find and return the right board with the board id
     * @param boardId
     * @return Board
     */
    //AI
    public Board getBoardById(UUID boardId) {
        return boardRepository.findById(boardId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Board not found"));
    }

    /**
     * Find and return the right board for a group id
     * @param groupId
     * @return Board
     */
    //AI
    public Board getBoardByGroupId(UUID groupId) {
        return boardRepository.findByGroupId(groupId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Board not found"));
    }

    // For future use with dynamic tasklists
    //AI
    public TaskList createTaskList(UUID boardId, String title, Status status) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Board not found"));
        TaskList taskList = new TaskList(title, board.getTaskLists().size(), status);
        board.addList(taskList);
        boardRepository.save(board);
        return taskList;
    }

    // For future use with dynamic tasklists
    //AI
    public void deleteTaskList(UUID boardId, TaskList taskList) {
        Board board = getBoardById(boardId);
        if (!board.containsList(taskList.getId())) {
            throw new IllegalArgumentException("TaskList not found");
        }
        if (!taskRepository.findByListId(taskList.getId()).isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete a list that contains tasks");
        }
        board.removeList(taskList.getId());
        boardRepository.save(board);
    }

    // For future use with dynamic tasklists
    //AI
    public void renameTaskList(UUID boardId, TaskList wantedTaskList, String title) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Board not found"));
        List<TaskList> taskLists = board.getTaskLists();
        for (TaskList taskList : taskLists) {
            if (taskList.getId().equals(wantedTaskList.getId())) {
                taskList.rename(title);
                boardRepository.save(board);
                return;
            }
        }
        throw new IllegalArgumentException("TaskList not found");
    }

    // For future use with dynamic tasklists
    public void reorderTaskList(UUID boardId, UUID listId, int newPosition) {
        Board board = getBoardById(boardId);
        board.reorderTaskList(listId, newPosition);
        boardRepository.save(board);
    }


}
