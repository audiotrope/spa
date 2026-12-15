package se.chalmers.group21.spa.model.persistence.supabase;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.database.SupabaseClient;
import se.chalmers.group21.spa.model.kanban.entities.Board;
import se.chalmers.group21.spa.model.kanban.entities.TaskList;
import se.chalmers.group21.spa.model.kanban.enums.Status;
import se.chalmers.group21.spa.model.kanban.repositorys.BoardRepository;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;

import java.io.IOException;
import java.util.*;

/**
 * Implementation of BoardRepository that stores boards in Supabase. A board is stored in the table boards, and
 * its task lists in the table task_lists. A board is read together with its lists in one request, and is
 * recreated with Board.restore and TaskList.restore, so it keeps the IDs and statuses it was saved with.
 * This class is copied from TaskRepoAPI and modified to work for a Board.
 * @author Thyra Öfverström
 */
public class BoardRepoAPI implements BoardRepository {
    private static final String BOARDS = "boards";
    private static final String LISTS = "task_lists";
    private static final String SELECT_WITH_LISTS = "select=*,task_lists(*)";

    private final SupabaseClient supabase;

    public BoardRepoAPI(SupabaseClient supabase) {
        this.supabase = supabase;
    }

    @Override
    public void save(Board board) {
        if (findById(board.getId()).isPresent()) {
            return;
        }
        post(BOARDS, boardRow(board).toString());
        if (!board.getTaskLists().isEmpty()) {
            post(LISTS, listRows(board).toString());
        }
    }

    @Override
    public Optional<Board> findById(UUID id) {
        return query("id=eq." + id);
    }

    @Override
    public Optional<Board> findByGroupId(UUID groupId) {
        return query("group_id=eq." + groupId);
    }

    private Optional<Board> query(String filter) {
        String body = get(BOARDS + "?" + filter + "&" + SELECT_WITH_LISTS);
        JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
        if (rows.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(toBoard(rows.get(0).getAsJsonObject()));
    }

    private JsonObject boardRow(Board board) {
        JsonObject row = new JsonObject();
        row.addProperty("id", board.getId().toString());
        row.addProperty("group_id", board.getGroupId().toString());
        return row;
    }

    private JsonArray listRows(Board board) {
        JsonArray rows = new JsonArray();
        for (TaskList list : board.getTaskLists()) {
            JsonObject row = new JsonObject();
            row.addProperty("id", list.getId().toString());
            row.addProperty("board_id", board.getId().toString());
            row.addProperty("title", list.getTitle());
            row.addProperty("position", list.getPosition());
            row.addProperty("status", list.getStatus().name());
            rows.add(row);
        }
        return rows;
    }

    private Board toBoard(JsonObject row) {
        List<TaskList> lists = new ArrayList<>();
        for (JsonElement list : row.getAsJsonArray(LISTS)) {
            lists.add(toTaskList(list.getAsJsonObject()));
        }
        return Board.restore(
                UUID.fromString(row.get("id").getAsString()),
                UUID.fromString(row.get("group_id").getAsString()),
                lists);
    }

    private TaskList toTaskList(JsonObject row) {
        return TaskList.restore(
                UUID.fromString(row.get("id").getAsString()),
                row.get("title").getAsString(),
                row.get("position").getAsInt(),
                Status.valueOf(row.get("status").getAsString().toUpperCase()));
    }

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
}