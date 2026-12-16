package se.chalmers.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import se.chalmers.group21.spa.service.SignInException;

class SignInExceptionTest {
    @Test
    void exceptionStoresCorrectStatusCode() {
        SignInException exception = new SignInException(401);

        assertEquals(401, exception.statusCode());
    }
}