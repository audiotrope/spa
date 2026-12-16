package se.chalmers.group21.spa.service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SupabaseAuthServiceTest {
    private SupabaseAuthService authService;
    
    @BeforeEach
    void setUp() {
        authService = new SupabaseAuthService();
    }

    @Test
    void getAcessTokenBeforeSignInThrowsException() {
        assertThrows(IllegalStateException.class, authService::getAccessToken);
    }

    @Test
    void sucessfulSignInReturnsCorrectSession() throws Exception {
        Session session = authService.signIn("test@test.com", "123456"); // This is bad! But it will do for now

        assertNotNull(session);
        assertEquals("test@test.com", session.userEmail());
        assertNotNull(session.accessToken());
        assertNotNull(session.refreshToken());
    }

    @Test
    void invalidSessionThrowsSignInException() {
        assertThrows(SignInException.class, () -> 
            authService.signIn("test@test.com", "wrongPass"));
    }
}