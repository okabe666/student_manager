package com.example.studentmanager.dto;

import com.example.studentmanager.entity.Role;
import com.example.studentmanager.entity.User;
import com.example.studentmanager.entity.UserStatus;
import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String realName,
        Role role,
        UserStatus status,
        LocalDateTime lastLoginAt,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRole(),
                user.getStatus(),
                user.getLastLoginAt(),
                user.getCreatedAt()
        );
    }
}
