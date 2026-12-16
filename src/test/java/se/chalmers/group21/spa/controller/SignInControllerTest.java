package se.chalmers.group21.spa.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javafx.application.Platform;
import se.chalmers.group21.spa.service.AuthService;
import se.chalmers.group21.spa.service.Session;
import se.chalmers.group21.spa.service.SignInException;

public class SignInControllerTest {
    private AuthService fakeAuthService;

    @BeforeAll
    static void initJavafx() {
        Platform.startup(() -> {});
    }

    @BeforeEach
    void setUp() {
        fakeAuthService = (email, password) ->
            new Session(
                "access-token",
                "refresh-token",
                "user-id",
                email,
                Instant.now().plusSeconds(3600));
    }

    // Used AI for this test
    @Test
    void successfulSignInCallsOnSuccess() throws Exception {
        CompletableFuture<Session> result = new CompletableFuture<>();

        Platform.runLater(() -> {
            SignInController controller =
                new SignInController(fakeAuthService, result::complete);

            controller.signIn("test@example.com", "password");
        });

        Session session = result.get(5, TimeUnit.SECONDS);

        assertNotNull(session);
    }
    @Test
    void sucessfulSignInReturnsCorrectSession() throws InterruptedException, ExecutionException {
        CompletableFuture<Session> result = new CompletableFuture<>();

        Platform.runLater(() -> {
            SignInController controller =
                new SignInController(fakeAuthService, result::complete);

            controller.signIn("test@example.com", "password");
        });

        Session session = result.get();

        assertEquals("test@example.com", session.userEmail());
        assertEquals("user-id", session.userId());
        assertEquals("access-token", session.accessToken());
        assertEquals("refresh-token", session.refreshToken());
    }

    @Test
    void failedSignInReEnablesView() throws Exception {
        CompletableFuture<Boolean> result = new CompletableFuture<>();

        AuthService failAuthService = (email, password) -> {
            throw new SignInException(401);
        };

        Platform.runLater(() -> {
            SignInController controller = new SignInController(failAuthService, session -> {});

            // Used AI to figure out this event listner
            controller.getView().disableProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue) {
                    result.complete(newValue);
                }
            });

            controller.signIn("test@example.com", "null");
        });

        assertFalse(result.get(5, TimeUnit.SECONDS));
    }

}
