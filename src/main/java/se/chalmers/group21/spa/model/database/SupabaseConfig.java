package se.chalmers.group21.spa.model.database;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * This is where we get the public URL and publishable key needed to connect to supabase. The URL and the key are put in
 * supabase.properties.
 * @author Carl Juréus
 */

public class SupabaseConfig {

    private static final Properties properties = new Properties();

    static {
        try (InputStream input = SupabaseConfig.class
                .getResourceAsStream("/supabase.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                    "Missing supabase.properties"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new RuntimeException(
                "Could not load Supabase configuration", e
            );
        }
    }

    public static String getUrl() {
        return properties.getProperty("supabase.url");
    }

    public static String getKey() {
        return properties.getProperty("supabase.key");
    }
}
