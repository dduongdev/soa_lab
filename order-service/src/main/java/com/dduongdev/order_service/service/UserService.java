package com.dduongdev.order_service.service;

import java.util.List;
import java.util.Optional;

import com.dduongdev.order_service.dto.UserResponseDTO;

public interface UserService {
    Optional<UserResponseDTO> getUserById(Long id);
    List<UserResponseDTO> getUsersByIds(List<Long> ids);
}
