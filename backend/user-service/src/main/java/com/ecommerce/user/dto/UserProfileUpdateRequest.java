package com.ecommerce.user.dto;

import jakarta.validation.constraints.Email;

public record UserProfileUpdateRequest(String nickname, String avatar, @Email String email) {
}
