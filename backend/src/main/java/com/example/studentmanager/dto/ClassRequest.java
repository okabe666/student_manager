package com.example.studentmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClassRequest(
        @NotBlank(message = "班级名称不能为空") @Size(max = 80) String name,
        @NotBlank(message = "专业不能为空") @Size(max = 80) String major,
        @NotBlank(message = "年级不能为空") @Size(max = 20) String grade,
        @Size(max = 50) String headTeacher
) {
}
