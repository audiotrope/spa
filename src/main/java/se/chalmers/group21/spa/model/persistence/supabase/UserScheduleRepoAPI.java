package se.chalmers.group21.spa.model.persistence.supabase;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.database.SupabaseClient;
import se.chalmers.group21.spa.model.schedule.repositorys.UserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;
import se.chalmers.group21.spa.model.schedule.entites.Event;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


/**
 * UserScheduleRepoAPI saves and loads user schedules in the Supabase database.
 * The schedule is saved in the user_schedules table, and its events are saved
 * in the events table. When a schedule is saved, the old version is deleted
 * and replaced with the new one.
 *
 * Some of these methods were made with help from AI (Claude), and I have
 * marked in the code where it has been used.
 *
 * @author Fredrik Nilsson
 */

public class UserScheduleRepoAPI implements UserScheduleRepository {
    private final SupabaseClient supabase;
    private final Gson gson = new Gson();

    public UserScheduleRepoAPI(SupabaseClient supabase) {
        this.supabase = supabase;
    }

    @Override
    public void save(UserSchedule schedule) {

        String json = gson.toJson(Map.of(
                "id", schedule.getId().toString(),
                "user_id", schedule.getUserId().toString()));

        JsonArray eventRows = new JsonArray();

        for (Event event : schedule.getSchedule()) {
            eventRows.add(eventToJson(event, schedule.getId())); // AI genorated line
        }

        try {
            supabase.delete("user_schedules?id=eq." + schedule.getId()); // AI-generated (Claude)
            supabase.post("user_schedules", json);

            if (!eventRows.isEmpty()) {
                supabase.post("events", eventRows.toString());
            }
        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<UserSchedule> findById(UUID id) {
        return findSchedule("user_schedules?id=eq." + id + "&select=id,user_id");
    }

    @Override
    public Optional<UserSchedule> findByUserId(UUID userId) {
        return findSchedule("user_schedules?user_id=eq." + userId + "&select=id,user_id");
    }

    @Override
    public void delete(UUID id) {
        try {
            supabase.delete("user_schedules?id=eq." + id);

        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

    }

    private Optional<UserSchedule> findSchedule(String path) {
        try {
            String body = supabase.get(path);
            JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
            if (rows.isEmpty()) {
                return Optional.empty();
            }
            JsonObject row = rows.get(0).getAsJsonObject();
            UUID scheduleId = UUID.fromString(row.get("id").getAsString());
            UUID userId = UUID.fromString(row.get("user_id").getAsString());

            String eventsBody = supabase.get("events?user_schedule_id=eq." + scheduleId + "&select=*"); // AI genorated

            JsonArray eventRows = JsonParser.parseString(eventsBody).getAsJsonArray(); // AI genorated line

            ArrayList<Event> events = new ArrayList<>();
            for (JsonElement eventRow : eventRows) {
                events.add(jsonToEvent(eventRow.getAsJsonObject())); // AI genorated line
            }

            return Optional.of(new UserSchedule(scheduleId, userId, events)); // AI genorated line

        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private Event jsonToEvent(JsonObject row) {

        ArrayList<String> locations = new ArrayList<>();
        if (row.has("locations") && !row.get("locations").isJsonNull()) { // AI genorated line
            for (JsonElement location : row.getAsJsonArray("locations")) {
                locations.add(location.getAsString());
            }
        }

        return new Event(
                UUID.fromString(row.get("id").getAsString()),
                LocalDateTime.parse(row.get("start_time").getAsString()),
                LocalDateTime.parse(row.get("end_time").getAsString()),
                getStringOrNull(row, "event_name"),
                getStringOrNull(row, "activity"),
                locations);
    }

    private JsonObject eventToJson(Event event, UUID scheduleId) {

        JsonObject row = new JsonObject();
        row.addProperty("id", event.getId().toString());
        row.addProperty("user_schedule_id", scheduleId.toString());
        row.addProperty("start_time", event.getStart().toString());
        row.addProperty("end_time", event.getEnd().toString());
        row.addProperty("event_name", event.getEventName());
        row.addProperty("activity", event.getActivity());

        JsonArray locations = new JsonArray();

        for (String location : event.getLocations()) {

            locations.add(location);

        }

        row.add("locations", locations);

        return row;

    }

    private String getStringOrNull(JsonObject row, String key) {
        if (!row.has(key) || row.get(key).isJsonNull()) { // AI genorated line
            return null;
        }
        return row.get(key).getAsString();
    }

}