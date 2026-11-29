package se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.Database.SupabaseClient;
import se.chalmers.group21.spa.model.Interfaces.UserRepository;
import se.chalmers.group21.spa.model.Interfaces.UserScheduleRepository;
import se.chalmers.group21.spa.model.User.User;
import se.chalmers.group21.spa.model.schedule.UserSchedule;
import se.chalmers.group21.spa.model.schedule.Event;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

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

        
            eventRows.add(eventToJson(event, schedule.getId())); // AI genorated line

        }

    try

    {
        supabase.post("user_schedules", json);
    }catch(
    IOException e)
    {
        throw new RuntimeException(e);
    }catch(
    InterruptedException e)
    {
        Thread.currentThread().interrupt();
        throw new RuntimeException(e);
    }}

    private JsonObject eventToJson(Event event, UUID scheduleId) {


    
        JsonObject row = new JsonObject();
        row.addProperty("id", event.getId());
        row.addProperty("user_schedule_id", schedules_id);
        


        return row

    }

    @Override
    public Optional<UserSchedule> findById(UUID id) {
        // TODO Auto-generated method stub

        throw new UnsupportedOperationException("Unimplemented method 'findById'");
    }

    @Override
    public Optional<UserSchedule> findByUserId(UUID userId) {
        // TODO Auto-generated method stub

        throw new UnsupportedOperationException("Unimplemented method 'findByUserId'");
    }

    @Override
    public void delete(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'delete'");
    }

}
