package org.timer2334.worktrack.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.timer2334.worktrack.dto.CreateUserRequest;
import org.timer2334.worktrack.dto.UpdateUserRequest;
import org.timer2334.worktrack.dto.UserResponse;
import org.timer2334.worktrack.exception.DuplicateResourceException;
import org.timer2334.worktrack.exception.ResourceNotFoundException;
import org.timer2334.worktrack.mapper.UserMapper;
import org.timer2334.worktrack.model.entity.User;
import org.timer2334.worktrack.model.enums.Role;
import org.timer2334.worktrack.repository.UserRepository;

import java.util.List;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(userMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getActiveEngineers() {
        return userRepository.findByRoleAndEnabledTrueOrderByFullNameAsc(Role.ENGINEER)
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllActiveUsers() {
        return userRepository.findByEnabledTrueOrderByFullNameAsc()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return userMapper.toResponse(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedUsername = request.username().trim();
        String normalizedEmail = request.email().trim().toLowerCase();

        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new DuplicateResourceException("Username already exists: " + normalizedUsername);
        }
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email already exists: " + normalizedEmail);
        }

        User user = new User();
        user.setUsername(normalizedUsername);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setDepartment(request.department().trim());
        user.setRole(request.role());
        user.setEnabled(true);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findEntityById(id);
        if (request.version() != null && !Objects.equals(user.getVersion(), request.version())) {
            throw new ObjectOptimisticLockingFailureException(User.class, id);
        }

        String normalizedEmail = request.email().trim().toLowerCase();
        if (!user.getEmail().equalsIgnoreCase(normalizedEmail) && userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("Email already exists: " + normalizedEmail);
        }

        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setDepartment(request.department().trim());
        user.setRole(request.role());
        user.setEnabled(request.enabled());

        if (request.newPassword() != null && !request.newPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        }

        return userMapper.toResponse(userRepository.saveAndFlush(user));
    }

    @Transactional
    public UserResponse toggleEnabled(Long id) {
        User user = findEntityById(id);
        user.setEnabled(!user.isEnabled());
        return userMapper.toResponse(userRepository.save(user));
    }
}
