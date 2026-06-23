package com.example.studentmanager.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record ScoreRequest(
        @NotNull(message = "学生不能为空") Long studentId,
        @NotNull(message = "课程不能为空") Long courseId,
        @NotNull(message = "成绩不能为空") @DecimalMin("0") @DecimalMax("100") BigDecimal score,
        @NotBlank(message = "学期不能为空") String semester
) {
}
