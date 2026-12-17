package se.chalmers.group21.spa.model.persistence.supabase;

import java.util.Optional;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.database.SupabaseClient;
import se.chalmers.group21.spa.model.schedule.repositorys.GroupScheduleRepository;
import se.chalmers.group21.spa.model.schedule.repositorys.UserScheduleRepository;
import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;
import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
import se.chalmers.group21.spa.model.schedule.entites.Event;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;
/**
 * GroupScheduleRepoAPI saves and loads group schedules in the Supabase
 * database. It implements GroupScheduleRepository. A group schedule is saved
 * as a row in the events table group_schedules, and its booked meetings are
 * saved
 * as rows in the events table, connected through group_schedule_id.
 * Events are converted to and from JSON when they are sent to and read
 * from the database.
 *
 * Some of these methods have been made with help from AI (Claude), and I have
 * marked in the code where it has been used.
 *
 * @author Fredrik Nilsson
 */

public class GroupScheduleRepoAPI implements GroupScheduleRepository {
    private final SupabaseClient supabase;
    private final Gson gson = new Gson();
    private final UserScheduleRepository userScheduleRepo;

    public GroupScheduleRepoAPI(SupabaseClient supabase, UserScheduleRepository userScheduleRepo) {
        this.supabase = supabase;
        this.userScheduleRepo = userScheduleRepo;
    }

    @Override
    public void save(GroupSchedule schedule) {
        String json = gson.toJson(Map.of(
                "id", schedule.getId().toString(),
                "group_id", schedule.getGroupId().toString()));

        JsonArray meetingRows = new JsonArray(); // AI generated line
        for (Event meeting : schedule.getSchedule()) { // AI generated line
            meetingRows.add(meetingToJson(meeting, schedule.getId())); // AI generated line
        }

        try {
            supabase.delete("group_schedules?id=eq." + schedule.getId()); // AI generated line
            supabase.post("group_schedules", json);

            if (!meetingRows.isEmpty()) { // AI generated line
                supabase.post("events", meetingRows.toString()); // AI generated line
            }

        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<GroupSchedule> findById(UUID id) {
        return findSchedule("group_schedules?id=eq." + id + "&select=id,group_id");
    }

    @Override
    public Optional<GroupSchedule> findByGroupId(UUID groupId) {
        return findSchedule("group_schedules?group_id=eq." + groupId + "&select=id,group_id");
    }

    @Override
    public void delete(UUID id) {
        try {
            supabase.delete("group_schedules?id=eq." + id);
            ;

        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

    }

    private Optional<GroupSchedule> findSchedule(String path) {
        try {
            String body = supabase.get(path);
            JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
            if (rows.isEmpty()) {
                return Optional.empty();
            }
            JsonObject row = rows.get(0).getAsJsonObject();
            UUID scheduleId = UUID.fromString(row.get("id").getAsString());
            UUID groupId = UUID.fromString(row.get("group_id").getAsString());

            String meetingsBody = supabase.get("events?group_schedule_id=eq." + scheduleId + "&select=*"); // AI
                                                                                                           // generated
                                                                                                           // line
            ArrayList<Event> bookedEvents = new ArrayList<>(); // AI generated line
            for (JsonElement meetingRow : JsonParser.parseString(meetingsBody).getAsJsonArray()) { // AI generated line
                bookedEvents.add(jsonToEvent(meetingRow.getAsJsonObject())); // AI generated line
            }

            return Optional.of(new GroupSchedule(scheduleId, groupId, bookedEvents));

        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private JsonObject meetingToJson(Event event, UUID gsid) {

        JsonObject row = new JsonObject();
        row.addProperty("id", event.getId().toString());
        row.addProperty("group_schedule_id", gsid.toString());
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
        return row.get(key).getAsString(); // AI generated line
    }

}
