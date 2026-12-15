package se.chalmers.group21.spa.service;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SupabaseAuthServiceTest {
    @Test
    void getAcessTokenBeforeSignInThrowsException() {
        SupabaseAuthService authService = new SupabaseAuthService();

        assertThrows(IllegalStateException.class, authService::getAccessToken);
    }
}