package com.example.studentmanager.dto;

import com.example.studentmanager.entity.Role;
import com.example.studentmanager.entity.UserStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "用户名不能为空") @Size(max = 50) String username,
        @Size(min = 6, max = 80, message = "密码长度至少6位") String password,
        @NotBlank(message = "姓名不能为空") @Size(max = 50) String realName,
        @NotNull(message = "角色不能为空") Role role,
        UserStatus status
) {
}
