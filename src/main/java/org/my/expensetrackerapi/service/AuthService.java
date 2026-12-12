package org.my.expensetrackerapi.service;

import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.auth.LoginRequest;
import org.my.expensetrackerapi.dto.auth.RegisterRequest;
import org.my.expensetrackerapi.dto.auth.TokenResponse;
import org.my.expensetrackerapi.dto.user.UserResponse;
import org.my.expensetrackerapi.entity.Role;
import org.my.expensetrackerapi.entity.User;
import org.my.expensetrackerapi.exception.BadRequestException;
import org.my.expensetrackerapi.exception.UnauthorizedException;
import org.my.expensetrackerapi.mapper.UserMapper;
import org.my.expensetrackerapi.repository.UserRepository;
import org.my.expensetrackerapi.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedUsername = request.username().trim();
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new BadRequestException("Username already exists: " + normalizedUsername);
        }

        String displayName = (request.name() != null && !request.name().isBlank())
                ? request.name().trim()
                : normalizedUsername;

        User user = User.builder()
                .name(displayName)
                .username(normalizedUsername)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid username or password");
        }

        return new TokenResponse(jwtService.generateToken(user), "Bearer");
    }
}