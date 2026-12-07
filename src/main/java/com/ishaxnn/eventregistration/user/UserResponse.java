package com.ishaxnn.eventregistration.user;

public record UserResponse(long id, String fullName, String email, UserRole role) {
}
