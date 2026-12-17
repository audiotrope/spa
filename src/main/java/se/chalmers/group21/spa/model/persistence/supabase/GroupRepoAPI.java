package se.chalmers.group21.spa.model.persistence.supabase;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.database.SupabaseClient;
import se.chalmers.group21.spa.model.group.Group;
import se.chalmers.group21.spa.model.group.Roles;
import se.chalmers.group21.spa.model.group.GroupRepository;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;
import se.chalmers.group21.spa.model.user.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

import com.google.gson.JsonElement;

/**
 * Defines the operations for accessing and managing groups in the application.
 *
 * The GroupRepoAPI acts as an interface between the application and supabase.
 * It specifies methods for creating, retrieving,
 * updating and deleting groups, as well as managing group membership.
 *
 * AI was used for parts of this class since I haven't worked much with connection to a database using API-keys.
 *
 * @author Carl Juréus
 */


public class GroupRepoAPI implements GroupRepository {
    private final SupabaseClient supabase;
    private final Gson gson = new Gson();

    public GroupRepoAPI(SupabaseClient supabase) {
        this.supabase = supabase;
    }

    /**
     * saves the group to the DB
     * @param group we want to save
     */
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

        } catch (IOException | InterruptedException  | SQLException | RefreshTokenException e) {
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
        } catch (IOException | InterruptedException | RefreshTokenException e) {
            throw new SQLException(e);
        }
    }

    /**
     *
     * @param groupId for the group we want to remove from
     * @param user we want to remove
     */
    @Override
    public void removeMember(UUID groupId, User user) throws SQLException {
        try {
            supabase.delete("group_members?group_id=eq." + groupId
                    + "&user_id=eq." + user.getUserId());
        } catch (IOException | InterruptedException | RefreshTokenException e) {
            throw new SQLException(e);
        }
    }

    /**
     * Created with help from AI
     * recreates the group in memory based on the information from Supabase
     */
    @Override
    public Group findGroupById(UUID id) {
        try {
            //gets the group
            String body = supabase.get("groups?id=eq." + id + "&select=id,name");
            JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
            if (rows.isEmpty()) {
                return null;
            }
            JsonObject row = rows.get(0).getAsJsonObject();
            Group group =new Group(UUID.fromString(row.get("id").getAsString()),row.get("name").getAsString());


            //gets members in JSON format. The for loop recreates the user with the information from the DB

            String memberBody = supabase.get(
                    "group_members?group_id=eq." + id + "&select=user_id,username,role");
            for (JsonElement element : JsonParser.parseString(memberBody).getAsJsonArray()) {
                JsonObject object = element.getAsJsonObject();
                User user = new User(
                        UUID.fromString(object.get("user_id").getAsString()),
                        object.get("username").getAsString());
                Roles role = Roles.valueOf(object.get("role").getAsString().toUpperCase());
                group.loadMember(user, role);
            }
            return group;


        } catch (IOException | InterruptedException | RefreshTokenException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * @param groupId the group we want to make a change in
     * @param userThatChanges the user that is performing the change
     * @param userToChange the user that we want to change the role of
     * @param role the new role
     */
    @Override
    public void changeRole(UUID groupId, User userThatChanges, User userToChange, Roles role)
            throws SQLException {
        String json = gson.toJson(Map.of("role", role.name().toLowerCase()));
        try {
            supabase.patch("group_members?group_id=eq." + groupId
                    + "&user_id=eq." + userToChange.getUserId(), json);
        } catch (IOException | InterruptedException | RefreshTokenException e) {
            throw new SQLException(e);
        }
    }

    /**
     * Created with help from AI
     * @param user, the user who we want to find all their groups for
     * @return A hashmap with group ID and what Role the member has in each group
     */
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

        } catch (IOException | InterruptedException | RefreshTokenException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * findGroupsIdByUser to find all the group ids' for the groups the user is a part of. The recreates the group
     * using said ID.
     * @return a HashMap of groups and roles
     */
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