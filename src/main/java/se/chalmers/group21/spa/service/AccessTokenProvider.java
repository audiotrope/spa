package se.chalmers.group21.spa.service;

import java.io.IOException;

import se.chalmers.group21.spa.service.SupabaseAuthService.RefreshTokenException;

public interface AccessTokenProvider {
    public String getAccessToken() throws IOException, InterruptedException, RefreshTokenException;
}
