package com.personalfinance.backend.controllers;

import com.personalfinance.backend.dto.UserDto;
import com.personalfinance.backend.entities.User;
import com.personalfinance.backend.exceptions.ResourceNotFoundException;
import com.personalfinance.backend.repositories.UserRepository;
import com.personalfinance.backend.services.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    public UserController(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping("/profile")
    public UserDto getProfile(Authentication authentication) {
        User user = getCurrentUser(authentication);
        return userService.convertToDto(user);
    }

    @PutMapping("/profile")
    public UserDto updateProfile(Authentication authentication, @Valid @RequestBody UserDto userDto) {
        User user = getCurrentUser(authentication);
        return userService.updateUser(user.getId(), userDto);
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResourceNotFoundException("User", "authentication", "missing");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));
    }
}
