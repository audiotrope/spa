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

import java.io.IOException;
import java.util.ArrayList;
import java.util.Map;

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

        try {
            supabase.post("group_schedules", json);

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

            String membersBody = supabase.get("group_members?group_id=eq." + groupId + "&select=user_id"); // AI
                                                                                                           // genorated
                                                                                                           // line
            JsonArray memberRows = JsonParser.parseString(membersBody).getAsJsonArray(); // AI genorated line

            ArrayList<UUID> usersID = new ArrayList<>();
            for (JsonElement r : memberRows) {
                usersID.add(UUID.fromString(r.getAsJsonObject().get("user_id").getAsString())); // AI genorated line
            }

            // AI-genererad (Claude): bokade tider hämtas när databasen har stöd för det
            GroupSchedule groupSchedule = new GroupSchedule(scheduleId, groupId, new ArrayList<>());

            for (UUID userID : usersID) {
                Optional<UserSchedule> userSchedule = userScheduleRepo.findByUserId(userID);

                if (userSchedule.isPresent()) {
                    groupSchedule.addMemberSchedule(userSchedule.get());
                }

            }

            return Optional.of(groupSchedule);

        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

}
