package se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.Database.SupabaseClient;
import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.enums.Roles;
import se.chalmers.group21.spa.model.Interfaces.GroupRepository;
import se.chalmers.group21.spa.model.User.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonElement;

/**
 * Defines the operations for accessing and managing groups in the application.
 *
 * The GroupRepoAPI acts as an interface between the application and supabas.
 * It specifies methods for creating, retrieving,
 * updating and deleting groups, as well as managing group membership.
 *
 * Different implementations can handle the data storage in different ways,
 * for example using an in-memory repository or a database.
 *
 * Much of the code below was given as a framework by AI but complemented by me. But I needed to use AI
 * for the better part of this class since I haven't worked at all with connection to a database using API-keys.
 * I wrote much of the GroupRepoJDBC and UserRepoJDBC before we decided to use and API based connection.
 * Therefore i used AI to translate the code I hade already written.
 *
 * @author Carl Juréus
 */


public class GroupRepoAPI implements GroupRepository {
    private final SupabaseClient supabase;
    private final Gson gson = new Gson();

    public GroupRepoAPI(SupabaseClient supabase) {
        this.supabase = supabase;
    }

    //Sparar gruppen till supabase
    @Override
    public void save(Group group) {
        String json = gson.toJson(Map.of(
                "id", group.getGroupCode().toString(),
                "name", group.getGroupName()
                ));
        try {
            supabase.post("groups", json);
            for (Map.Entry<User, Roles> entry : group.getMembers().entrySet()) {
                addMember(group.getGroupCode(), entry.getKey(), entry.getValue());
            }

        } catch (IOException | InterruptedException  | SQLException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void addMember(UUID groupId, User user) throws SQLException {
        addMember(groupId, user, Roles.MEMBER);
    }


    //Sparar gruppmedlemmar till supbase, group_members
    public void addMember(UUID groupId, User user, Roles role) throws SQLException {
        String json = gson.toJson(Map.of(
                "group_id", groupId.toString(),
                "user_id", user.getUserId().toString(),
                "username", user.getUsername(),
                "role", role.name().toLowerCase()));
        try {
            supabase.post("group_members", json);
        } catch (IOException | InterruptedException e) {
            throw new SQLException(e);
        }
    }

    @Override
    public void removeMember(UUID groupId, User user) throws SQLException {
        try {
            supabase.delete("group_members?group_id=eq." + groupId
                    + "&user_id=eq." + user.getUserId());
        } catch (IOException | InterruptedException e) {
            throw new SQLException(e);
        }
    }

    @Override
    //Skapar ny grupp i minnet med information från databasen
    public Group findGroupById(UUID id) {
        try {
            //Hämtar gruppen från Supabase
            String body = supabase.get("groups?id=eq." + id + "&select=id,name");
            JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
            if (rows.isEmpty()) {
                return null;
            }
            JsonObject row = rows.get(0).getAsJsonObject();
            Group group =new Group(UUID.fromString(row.get("id").getAsString()),row.get("name").getAsString());

            //Hämtar medlemmarna i supabase
            String memberBody = supabase.get(
                    "group_members?group_id=eq." + id + "&select=user_id,username,role");
            for (JsonElement el : JsonParser.parseString(memberBody).getAsJsonArray()) {
                JsonObject m = el.getAsJsonObject();
                User user = new User(
                        UUID.fromString(m.get("user_id").getAsString()),
                        m.get("username").getAsString());
                Roles role = Roles.valueOf(m.get("role").getAsString().toUpperCase());
                group.loadMember(user, role);
            }
            return group;


        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void changeRole(UUID groupId, User userThatChanges, User userToChange, Roles role)
            throws SQLException {
        String json = gson.toJson(Map.of("role", role.name().toLowerCase()));
        try {
            supabase.patch("group_members?group_id=eq." + groupId
                    + "&user_id=eq." + userToChange.getUserId(), json);
        } catch (IOException | InterruptedException e) {
            throw new SQLException(e);
        }
    }

    public HashMap<UUID, String> findGroupsIdByUser(User user) {
        try {
            String body = supabase.get(
                    "group_members?user_id=eq." + user.getUserId() + "&select=group_id,role"
            );

            JsonArray rows = JsonParser.parseString(body).getAsJsonArray();

            HashMap<UUID, String> groupIdsAndRole = new HashMap<>();

            for (JsonElement element : rows) {
                JsonObject row = element.getAsJsonObject();

                UUID groupId = UUID.fromString(
                        row.get("group_id").getAsString()
                );
                String role = row.get("role").getAsString();

                groupIdsAndRole.put(groupId, role);
            }

            return groupIdsAndRole;

        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public HashMap<Group, String> findGroupsByUser(User user) {
        HashMap<UUID, String> groupIds = findGroupsIdByUser(user);
        HashMap<Group, String> groupsAndRole = new HashMap<>();

        for (Map.Entry<UUID, String> entry : groupIds.entrySet()) {
            Group group = findGroupById(entry.getKey());
            if (group != null) {
                groupsAndRole.put(group, entry.getValue());
            }
        }
        return groupsAndRole;
    }
}