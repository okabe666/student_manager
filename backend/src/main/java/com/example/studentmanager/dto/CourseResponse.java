package com.example.studentmanager.dto;

import com.example.studentmanager.entity.Course;
import java.math.BigDecimal;

public record CourseResponse(Long id, String courseNo, String name, BigDecimal credit, Long teacherId, String teacherName) {
    public static CourseResponse from(Course item) {
        return new CourseResponse(
                item.getId(),
                item.getCourseNo(),
                item.getName(),
                item.getCredit(),
                item.getTeacher() == null ? null : item.getTeacher().getId(),
                item.getTeacher() == null ? null : item.getTeacher().getRealName()
        );
    }
}
