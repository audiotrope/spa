package se.chalmers.group21.spa.model.database;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import se.chalmers.group21.spa.service.AccessTokenProvider;
import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;

/**
 *
 * Client responsible for communicating with the Supabase database through its REST API.
 *
 * The SupabaseClient handels the requests and responses and provides functions such as GET,POST, PATCH and DELETE
 * GET is used to get information from the DB, for example get(users?select=) gets us everything from the user table.
 * POST creates the data we want to send to Supabase, for example creates groups.
 * PATCH is used to update already existing data from the DB, for example update a users username
 * DELETE does what you expect and deletes information from the DB.
 *
 * The client gets the Supabase API and URL from SupabaseConfig and communicates with the database
 *
 * Big parts of this was created with the help of AI since we had never worked with this before.
 * @author Carl Juréus
 *
 */

public class SupabaseClient {
    private final String baseUrl;
    private final String apiKey;
    private final HttpClient client = HttpClient.newHttpClient();
    private final AccessTokenProvider tokenProvider;

    public SupabaseClient(AccessTokenProvider tokenProvider) {
        String url = SupabaseConfig.getUrl();
        String key = SupabaseConfig.getKey();
        if (url == null || key == null) {
            throw new IllegalStateException(
                    "SUPABASE_URL och SUPABASE_PUBLISHABLE_KEY måste vara satta");
        }
        this.baseUrl = url + "/rest/v1/";
        this.apiKey = key;
        this.tokenProvider = tokenProvider;
    }
    //returns a builder which is used to create and HTTP-request
    private HttpRequest.Builder request(String path) throws IOException, InterruptedException, RefreshTokenException {
        return HttpRequest.newBuilder()                                     // creates the builder
                .uri(URI.create(baseUrl + path))                            // Decides where to send the request. URI.create makes the text to URI-object tha java can read
                .timeout(Duration.ofSeconds(10))                            // sets the maximum time that the program waits for the request to be made
                .header("apikey", apiKey)                             // attaches the API-key so that Supabase know which project to connect to
                .header("Authorization", "Bearer " + tokenProvider.getAccessToken())    // authentication method
                .header("Content-Type", "application/json");    // tells Supabase that we send the information i JSON-format
    }
    // Sends the request created above,
    private String send(HttpRequest req) throws IOException, InterruptedException {
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() >= 300) {
            throw new IOException("Supabase-fel " + res.statusCode() + ": " + res.body());
        }
        return res.body();
    }

    /**
     *
     * @param path is the relative path used in the repos to access the correct tables in the DB
     * @return the response from Supabase
     * get() fetches data from the DB
     * post() adds data to the DB
     * patch() updates the tables in the DB
     * delete() deletes rows from the DB
     */

    public String get(String path) throws IOException, InterruptedException, RefreshTokenException {
        return send(request(path).GET().build());
    }

    public String post(String table, String json) throws IOException, InterruptedException, RefreshTokenException {
        return send(request(table).POST(HttpRequest.BodyPublishers.ofString(json)).build());
    }

    public String patch(String path, String json) throws IOException, InterruptedException, RefreshTokenException {
        return send(request(path).method("PATCH", HttpRequest.BodyPublishers.ofString(json)).build());
    }

    public String delete(String path) throws IOException, InterruptedException, RefreshTokenException {
        return send(request(path).DELETE().build());
    }
}
