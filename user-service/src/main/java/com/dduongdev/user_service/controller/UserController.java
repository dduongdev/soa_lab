package com.dduongdev.user_service.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.dduongdev.user_service.dto.CreateUserRequestDTO;
import com.dduongdev.user_service.dto.UserResponseDTO;
import com.dduongdev.user_service.entity.User;
import com.dduongdev.user_service.mapper.UserMapper;
import com.dduongdev.user_service.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {
	@Autowired
	private UserService userService;

	@GetMapping("/by-username/{username}")
	public ResponseEntity<User> getUserByUsername(@PathVariable String username) {
		Optional<User> user = userService.findByUsername(username);
		return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@PostMapping("/create")
	public ResponseEntity<User> createUser(@RequestBody CreateUserRequestDTO request) {
		User createdUser = userService.createUser(request);
		return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
	}

	@GetMapping(value = "/batch")
	public ResponseEntity<Iterable<UserResponseDTO>> getUsersByIds(@RequestParam List<Long> ids) {
		Iterable<UserResponseDTO> users = userService.findByIds(ids).stream()
                                  .map(UserMapper::toUserResponseDTO)
								  .collect(Collectors.toList());
		return ResponseEntity.ok(users);
	}

	@GetMapping("/{id}")
	public ResponseEntity<User> getUserById(@PathVariable Long id) {
		Optional<User> user = userService.findById(id);
		return user.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}
}