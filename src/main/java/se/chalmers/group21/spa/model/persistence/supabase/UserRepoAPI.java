package se.chalmers.group21.spa.model.persistence.supabase;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.database.SupabaseClient;
import se.chalmers.group21.spa.model.user.UserRepository;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;
import se.chalmers.group21.spa.model.user.User;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

/**
 * Defines the operations for accessing and managing users in the application.
 *
 * The UserRepoAPI acts as an interface between the application and supabase.
 * It specifies methods for creating, retrieving, updating and deleting users.
 *
 * AI helped to write this class. The main thing AI wrote is the different paths needed to find the users based on
 * what type of find method was used.
 *
 * @author Carl Juréus
 */

public class UserRepoAPI implements UserRepository {
    private final SupabaseClient supabase;
    private final Gson gson = new Gson();

    public UserRepoAPI(SupabaseClient supabase) {
        this.supabase = supabase;
    }

    /**
     * Saves the user in the DB
     * @param user we want to save
     */
    @Override
    public void saveUser(User user) {
        String json = gson.toJson(Map.of(
                "id", user.getUserId().toString(),
                "username", user.getUsername()));
        try {
            supabase.post("users", json);
        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * @param userId of the user we want to recreate
     * @return a recreated user with the information from the DB
     */
    @Override
    public User findUserById(UUID userId) {
        return findUser("users?id=eq." + userId + "&select=id,username");
    }

    /**
     *
     * @param username of the user we want to find. This works since usernames are unique.
     * @return a user with that username
     */
    @Override
    public User findByUsername(String username) {
        String encoded = URLEncoder.encode(username, StandardCharsets.UTF_8);
        return findUser("users?username=eq." + encoded + "&select=id,username");
    }

    /**
     * changes the username of a user in the DB
     * @param userId of the user we want to change the name of
     * @param newUsername is the new username
     */
    @Override
    public void updateUsername(UUID userId, String newUsername) {
        String json = gson.toJson(Map.of("username", newUsername));
        try {
            supabase.patch("users?id=eq." + userId, json);
        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    /**
     *
     * @param path is the end of the base path from Supabase client used to connect to Supabase.
     * @return a recreated user.
     */
    private User findUser(String path) {
        try {
            String body = supabase.get(path);
            JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
            if (rows.isEmpty()) {
                return null;
            }
            JsonObject row = rows.get(0).getAsJsonObject();
            return new User(
                    UUID.fromString(row.get("id").getAsString()),
                    row.get("username").getAsString());
        } catch (IOException | RefreshTokenException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}