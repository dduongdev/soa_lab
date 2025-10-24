package com.dduongdev.order_service.dto;

import java.time.LocalDateTime;

enum UserRole {

}

public record UserResponseDTO(
    Long id,
    String username,
    UserRole role,
    LocalDateTime createdAt
) {
} 
