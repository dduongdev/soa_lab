package com.dduongdev.user_service.mapper;

import com.dduongdev.user_service.dto.UserResponseDTO;
import com.dduongdev.user_service.entity.User;

public class UserMapper {
    public static UserResponseDTO toUserResponseDTO(User user) {
        return new UserResponseDTO(
            user.getId(),
            user.getUsername(),
            user.getRole(),
            user.getCreatedAt()
        );
    }
}
