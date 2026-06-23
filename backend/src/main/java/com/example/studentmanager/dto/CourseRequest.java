package com.example.studentmanager.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CourseRequest(
        @NotBlank(message = "课程编号不能为空") @Size(max = 30) String courseNo,
        @NotBlank(message = "课程名称不能为空") @Size(max = 80) String name,
        @NotNull(message = "学分不能为空") @DecimalMin(value = "0.5", message = "学分必须大于0") BigDecimal credit,
        Long teacherId
) {
}
