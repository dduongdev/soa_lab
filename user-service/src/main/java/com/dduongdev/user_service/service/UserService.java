package com.dduongdev.user_service.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.dduongdev.user_service.dto.CreateUserRequestDTO;
import com.dduongdev.user_service.entity.User;
import com.dduongdev.user_service.exception.UserAlreadyExistsException;
import com.dduongdev.user_service.repository.UserRepository;

@Service
public class UserService {
	private static final Logger log = LoggerFactory.getLogger(UserService.class);

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	public User createUser(CreateUserRequestDTO request) {
		if (userRepository.findByUsername(request.username()).isPresent()) {
			throw new UserAlreadyExistsException("Username '" + request.username() + "' is already taken.");
		}

		User newUser = new User(request.username(), passwordEncoder.encode(request.password()));
		User savedUser = userRepository.save(newUser);
		log.info("New user created with ID: {}", savedUser.getId());
		return savedUser;
	}

	public Optional<User> findByUsername(String username) {
		return userRepository.findByUsername(username);
	}

	public Optional<User> findById(Long id) {
		return userRepository.findById(id);
	}

	public List<User> findByIds(List<Long> ids) {
		return userRepository.findAllById(ids);
	}
}