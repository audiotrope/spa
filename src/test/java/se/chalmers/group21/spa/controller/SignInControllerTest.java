package se.chalmers.group21.spa.controller;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import se.chalmers.group21.spa.service.AuthService;
import se.chalmers.group21.spa.service.Session;

public class SignInControllerTest {
    private AuthService fakeAuthService;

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

    @Test
    void sucesssfulSignInCallsOnSucess() {
        
    }

    @Test
    void sucessfulSignInReturnsCorrectSession() {}

    @Test
    void failedSignInDisplaysError() {}
    
}
