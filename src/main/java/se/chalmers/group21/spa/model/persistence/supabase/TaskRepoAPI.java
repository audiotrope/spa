package se.chalmers.group21.spa.model.persistence.supabase;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.database.SupabaseClient;
import se.chalmers.group21.spa.model.kanban.entities.Task;
import se.chalmers.group21.spa.model.kanban.entities.TaskAssignment;
import se.chalmers.group21.spa.model.kanban.enums.Status;
import se.chalmers.group21.spa.model.kanban.enums.TaskType;
import se.chalmers.group21.spa.model.kanban.repositorys.TaskRepository;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Implementation of TaskRepository that stores tasks in Supabase. A task is stored in the table tasks, and the
 * users assigned to a group task are stored in the table task_assignments. Rows are converted to tasks with
 * Task.restore, so tasks keep the ID, status and assignments they were saved with.
 * This file was originally copied from UserScheduleRepoAPI and was modified to work for Tasks.
 * @author Thyra Öfverström
 */
public class TaskRepoAPI implements TaskRepository {
    private static final String TASKS = "tasks";
    private static final String ASSIGNMENTS = "task_assignments";
    private static final String SELECT_WITH_ASSIGNMENTS = "select=*,task_assignments(user_id)";

    private final SupabaseClient supabase;

    public TaskRepoAPI(SupabaseClient supabase) {
        this.supabase = supabase;
    }

    /**
     * Saves a task to the database
     * @param task
     */
    @Override
    public void save(Task task) {
        delete(TASKS + "?id=eq." + task.getId());
        post(TASKS, toRow(task).toString());
        if (!task.getAssignments().isEmpty()) {
            post(ASSIGNMENTS, toAssignmentRows(task).toString());
        }
    }

    /**
     * Find and return the task through its id
     * @param id
     * @return Optional<Task>
     */
    @Override
    public Optional<Task> findById(UUID id) {
        return queryTasks("id=eq." + id).stream().findFirst();
    }

    /**
     * Deletes a task
     * @param id
     */
    @Override
    public void delete(UUID id) {
        delete(TASKS + "?id=eq." + id);
    }

    /**
     * Find and return a tasks through list id
     * @param listId
     * @return List<Task>
     */
    @Override
    public List<Task> findByListId(UUID listId) {
        return queryTasks("list_id=eq." + listId);
    }

    /**
     * Find and return all personal task for a user
     * @param userId
     * @return List<Task>
     */
    @Override
    public List<Task> findPersonal(UUID userId) {
        return queryTasks("type=eq." + TaskType.PERSONAL.name() + "&owner_id=eq." + userId);
    }

    /**
     * Find and return all assigned task for a user
     * @param userId
     * @return List<Task>
     */
    @Override
    public List<Task> findAssignedGroup(UUID userId) {
        String body = get(ASSIGNMENTS + "?user_id=eq." + userId + "&select=task_id");       List<String> taskIds = new ArrayList<>();
        for (JsonElement row : JsonParser.parseString(body).getAsJsonArray()) {
            taskIds.add(row.getAsJsonObject().get("task_id").getAsString());
        }
        if (taskIds.isEmpty()) {
            return List.of();
        }
        return queryTasks("id=in.(" + String.join(",", taskIds) + ")");
    }

    /**
     * Loads a task together with its assignments
     * @param filter
     * @return List<Task>
     */
    private List<Task> queryTasks(String filter) {
        String body = get(TASKS + "?" + filter + "&" + SELECT_WITH_ASSIGNMENTS);        List<Task> tasks = new ArrayList<>();
        for (JsonElement row : JsonParser.parseString(body).getAsJsonArray()) {
            tasks.add(toTask(row.getAsJsonObject()));
        }
        return tasks;
    }

    /**
     * Converts a task to a row in the task table in the databasse
     * @param task
     * @return JsonObject
     */
    private JsonObject toRow(Task task) {
        JsonObject row = new JsonObject();
        row.addProperty("id", task.getId().toString());
        row.addProperty("owner_id", textOrNull(task.getOwnerId()));
        row.addProperty("title", task.getTitle());
        row.addProperty("description", task.getDescription());
        row.addProperty("status", task.getStatus().name());
        row.addProperty("deadline", textOrNull(task.getDeadline()));
        row.addProperty("type", task.getType().name());
        row.addProperty("board_id", textOrNull(task.getBoardId()));
        row.addProperty("list_id", textOrNull(task.getListId()));
        return row;
    }

    /**
     * Convert task assignments to a rows in the table task_assignment in the database
     * @param task
     * @return JsonArray
     */
    private JsonArray toAssignmentRows(Task task) {
        JsonArray rows = new JsonArray();
        for (TaskAssignment assignment : task.getAssignments()) {
            JsonObject row = new JsonObject();
            row.addProperty("task_id", task.getId().toString());
            row.addProperty("user_id", assignment.getUserId().toString());
            rows.add(row);
        }
        return rows;
    }

    /**
     * Converts a row to a task through task.restore() together with assignments
     * @param row
     * @return Task
     */
    private Task toTask(JsonObject row) {
        Set<UUID> assignedUserIds = new HashSet<>();
        if (row.has(ASSIGNMENTS) && row.get(ASSIGNMENTS).isJsonArray()) {
            for (JsonElement assignment : row.getAsJsonArray(ASSIGNMENTS)) {
                assignedUserIds.add(UUID.fromString(assignment.getAsJsonObject().get("user_id").getAsString()));
            }
        }
        String deadline = text(row, "deadline");
        return Task.restore(
                UUID.fromString(text(row, "id")),
                text(row, "title"),
                text(row, "description"),
                Status.valueOf(text(row, "status").toUpperCase()),
                deadline == null ? null : LocalDate.parse(deadline),
                TaskType.valueOf(text(row, "type").toUpperCase()),
                uuidOrNull(row, "owner_id"),
                uuidOrNull(row, "board_id"),
                uuidOrNull(row, "list_id"),
                assignedUserIds);
    }

    /**
     * Reads a text column, and returns null if the column is missing or null in the row
     * @param row
     * @param key
     * @return String
     */
    private static String text(JsonObject row, String key) {
        if (!row.has(key) || row.get(key).isJsonNull()) {
            return null;
        }
        return row.get(key).getAsString();
    }

    /**
     * Reads a UUID column, and returns null if the column is missing or null in the row
     * @param row
     * @param key
     * @return UUID
     */
    private static UUID uuidOrNull(JsonObject row, String key) {
        String value = text(row, key);
        return value == null ? null : UUID.fromString(value);
    }

    /**
     * Converts a value to text, or returns null if the value is null
     * @param value
     * @return String
     */
    private static String textOrNull(Object value) {
        return value == null ? null : value.toString();
    }

    /**
     * Sends GET request to supabase
     * @param path
     * @return
     */
    private String get(String path) {
        try {
            return supabase.get(path);
        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends POST request to supabase
     * @param table
     * @param json
     */
    private void post(String table, String json) {
        try {
            supabase.post(table, json);
        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    /**
     * Sends DELETE request to supabase
     * @param path
     */
    private void delete(String path) {
        try {
            supabase.delete(path);
        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}