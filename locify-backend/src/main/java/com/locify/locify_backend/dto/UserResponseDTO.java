package com.locify.locify_backend.dto;

import com.locify.locify_backend.entity.UserStatus;

import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String fullName,
        String email,
        String phone,
        String role,
        UserStatus status,
        Boolean emailVerified
) {
}