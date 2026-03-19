package com.ecommerce.user.dto;

public record UserResponse(
        Long userId,
        String username,
        String nickname,
        String avatar,
        String phone,
        String email,
        int points,
        int level) {
}
