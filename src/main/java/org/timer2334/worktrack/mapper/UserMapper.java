package org.timer2334.worktrack.mapper;

import org.springframework.stereotype.Component;
import org.timer2334.worktrack.dto.UserResponse;
import org.timer2334.worktrack.model.entity.User;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.getDepartment(),
                user.getRole(),
                user.isEnabled(),
                user.getCreatedAt(),
                user.getVersion()
        );
    }
}
