package com.personalfinance.backend.controllers;

import com.personalfinance.backend.dto.AuthRequest;
import com.personalfinance.backend.dto.AuthResponse;
import com.personalfinance.backend.dto.RegisterRequest;
import com.personalfinance.backend.dto.UserDto;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.exceptions.ValidationException;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.security.JwtUtil;
import com.personalfinance.backend.security.UserDetailsImpl;
import com.personalfinance.backend.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, UserRepository userRepository, JwtUtil jwtUtil) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        UserDto userDto = userService.registerUser(registerRequest);
        User user = userRepository.findById(userDto.getId())
                .orElseThrow(() -> new ValidationException("Unable to load newly created user"));

        String token = jwtUtil.generateTokenWithUserId(UserDetailsImpl.build(user), user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new AuthResponse(token, userDto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest authRequest) {
        if (!userService.validateCredentials(authRequest.getUsernameOrEmail(), authRequest.getPassword())) {
            throw new ValidationException("credentials", "Invalid username/email or password");
        }

        User user = findUser(authRequest.getUsernameOrEmail());
        String token = jwtUtil.generateTokenWithUserId(UserDetailsImpl.build(user), user.getId());
        return ResponseEntity.ok(new AuthResponse(token, userService.convertToDto(user)));
    }

    private User findUser(String usernameOrEmail) {
        return usernameOrEmail.contains("@")
                ? userRepository.findByEmail(usernameOrEmail)
                    .orElseThrow(() -> new ValidationException("credentials", "Invalid username/email or password"))
                : userRepository.findByUsername(usernameOrEmail)
                    .orElseThrow(() -> new ValidationException("credentials", "Invalid username/email or password"));
    }
}
