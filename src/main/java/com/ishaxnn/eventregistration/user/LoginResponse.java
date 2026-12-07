package com.ishaxnn.eventregistration.user;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
