package com.dduongdev.order_service.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.dduongdev.order_service.dto.UserResponseDTO;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final RestTemplate restTemplate;

    @Value("${user.service.url}")
    private String userServiceUrl;

    @Override
    public Optional<UserResponseDTO> getUserById(Long id) {
        String url = userServiceUrl + "/" + id;
        UserResponseDTO user = restTemplate.getForObject(url, UserResponseDTO.class);
        return Optional.ofNullable(user);
    }

    @Override
    public List<UserResponseDTO> getUsersByIds(List<Long> ids) {
        String url = userServiceUrl + "/batch?ids=" + String.join(",", ids.stream().map(String::valueOf).toArray(String[]::new));
        UserResponseDTO[] users = restTemplate.getForObject(url, UserResponseDTO[].class);
        return List.of(users);
    }
    
}
