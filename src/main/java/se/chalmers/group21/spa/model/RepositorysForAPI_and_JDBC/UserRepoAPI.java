package se.chalmers.group21.spa.model.RepositorysForAPI_and_JDBC;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import se.chalmers.group21.spa.model.Database.SupabaseClient;
import se.chalmers.group21.spa.model.interfaces.UserRepository;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;
import se.chalmers.group21.spa.model.User.User;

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
 * AI was used for the better part of this class since I haven't worked at all with connection to a database using API-keys.
 * I wrote much of the GroupRepoJDBC and UserRepoJDBC before we decided to use and API based connection.
 * Therefore, I used AI to help me translate the code I hade already written.
 *
 * @author Carl Juréus
 */

public class UserRepoAPI implements UserRepository {
    private final SupabaseClient supabase;
    private final Gson gson = new Gson();

    public UserRepoAPI(SupabaseClient supabase) {
        this.supabase = supabase;
    }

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

    @Override
    public User findUserById(UUID userId) {
        return findUser("users?id=eq." + userId + "&select=id,username");
    }

    @Override
    public User findByUsername(String username) {
        String encoded = URLEncoder.encode(username, StandardCharsets.UTF_8);
        return findUser("users?username=eq." + encoded + "&select=id,username");
    }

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