package com.dduongdev.user_service.dto;

import java.time.LocalDateTime;

import com.dduongdev.user_service.entity.UserRole;

public record UserResponseDTO(
    Long id,
    String username,
    UserRole role,
    LocalDateTime createdAt
) {}