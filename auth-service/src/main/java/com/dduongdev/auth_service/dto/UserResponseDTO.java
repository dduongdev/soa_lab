package com.dduongdev.auth_service.dto;

import java.time.LocalDate;

public record UserResponseDTO(Long id, String username, String password, UserRole role, LocalDate createdAt) {
}
