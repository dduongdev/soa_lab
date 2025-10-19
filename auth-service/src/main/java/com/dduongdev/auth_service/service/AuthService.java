package com.dduongdev.auth_service.service;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.dduongdev.auth_service.dto.AuthRequestDTO;
import com.dduongdev.auth_service.dto.AuthResponseDTO;
import com.dduongdev.auth_service.dto.UserResponseDTO;

@Service
public class AuthService {
	private static final Logger log = LoggerFactory.getLogger(AuthService.class);

	@Autowired
	private RestTemplate restTemplate;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	@Value("${user.service.url}")
	private String userServiceUrl;

	public void register(AuthRequestDTO request) {
		restTemplate.postForObject(userServiceUrl + "/create", request, Void.class);
		log.info("Registration request sent for username: {}", request.username());
	}

	public AuthResponseDTO login(AuthRequestDTO request) {
		log.info("Login attempt for username: {}", request.username());

		UserResponseDTO userResponse;
		try {
			userResponse = restTemplate.getForObject(userServiceUrl + "/by-username/" + request.username(),
					UserResponseDTO.class);
		} catch (HttpClientErrorException.NotFound e) {
			log.warn("Login failed: User not found with username '{}'", request.username());
			throw new RuntimeException("User not found or invalid credentials.");
		}

		if (userResponse == null) {
			log.warn("Login failed: User service returned null for username '{}'", request.username());
			throw new RuntimeException("User not found or invalid credentials.");
		}

		if (!passwordEncoder.matches(request.password(), userResponse.password())) {
			log.warn("Login failed: Invalid password for username '{}'", request.username());
			throw new RuntimeException("User not found or invalid credentials.");
		}

		Map<String, Object> extraClaims = new HashMap<>();
		extraClaims.put("role", userResponse.role().name());

		String token = jwtService.generateToken(extraClaims, String.valueOf(userResponse.id()));

		log.info("Login successful for username: {}. Token generated for userId: {}.", request.username(),
				userResponse.id());
		return new AuthResponseDTO(token);
	}
}