package com.oms.service.impl;

import com.oms.dto.request.LoginRequest;
import com.oms.dto.request.RegisterRequest;
import com.oms.dto.response.AuthResponse;
import com.oms.entity.Role;
import com.oms.entity.User;

import com.oms.exception.InvalidCredentialsException;
import com.oms.exception.ResourceAlreadyExistsException;
import com.oms.repository.UserRepository;
import com.oms.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Register request received for email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("User already exists with this email");
        }

        Role role = new Role();
        role.setName("ROLE_USER");
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(role))
                .build();

        userRepository.save(user);

        log.info("User registered successfully with email: {}", request.getEmail());

        return AuthResponse.builder()
                .message("User registered successfully")
                .token("DUMMY_TOKEN")
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login request received for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        log.info("User logged in successfully with email: {}", request.getEmail());

        return AuthResponse.builder()
                .message("Login successful")
                .token("DUMMY_TOKEN")
                .build();
    }
}