package com.ecommerce.user.dto;

public record AuthResponse(
        Long userId,
        String username,
        String avatar,
        String accessToken,
        String refreshToken,
        int expiresIn) {
}
