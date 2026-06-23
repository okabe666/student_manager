package com.example.studentmanager.dto;

import com.example.studentmanager.entity.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record StudentRequest(
        @NotBlank(message = "学号不能为空") @Size(max = 30) String studentNo,
        @NotBlank(message = "姓名不能为空") @Size(max = 50) String name,
        @NotNull(message = "性别不能为空") Gender gender,
        LocalDate birthday,
        @Size(max = 30) String phone,
        @Email(message = "邮箱格式不正确") @Size(max = 100) String email,
        @Size(max = 20) String enrollmentYear,
        Long classId,
        Long userId
) {
}
