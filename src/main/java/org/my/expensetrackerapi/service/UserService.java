package org.my.expensetrackerapi.service;

import lombok.RequiredArgsConstructor;
import org.my.expensetrackerapi.dto.user.UserResponse;
import org.my.expensetrackerapi.entity.Role;
import org.my.expensetrackerapi.exception.NotFoundException;
import org.my.expensetrackerapi.mapper.UserMapper;
import org.my.expensetrackerapi.repository.UserRepository;
import org.my.expensetrackerapi.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id, AuthenticatedUser currentUser) {
        if (currentUser.isUser() && !currentUser.id().equals(id)) {
            throw new NotFoundException("User not found with id: " + id);
        }
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));
    }

    @Transactional
    public UserResponse updateUserRole(Long id, Role role) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));
        user.setRole(role);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}