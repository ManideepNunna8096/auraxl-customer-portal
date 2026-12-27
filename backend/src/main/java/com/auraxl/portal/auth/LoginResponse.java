package com.auraxl.portal.auth;

import com.auraxl.portal.user.UserResponse;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds,
                            UserResponse user) {
}