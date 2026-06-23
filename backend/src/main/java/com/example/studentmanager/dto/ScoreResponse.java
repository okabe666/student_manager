package com.example.studentmanager.dto;

import com.example.studentmanager.entity.Score;
import java.math.BigDecimal;

public record ScoreResponse(
        Long id,
        Long studentId,
        String studentNo,
        String studentName,
        Long courseId,
        String courseNo,
        String courseName,
        BigDecimal score,
        String semester,
        Long teacherId,
        String teacherName
) {
    public static ScoreResponse from(Score item) {
        return new ScoreResponse(
                item.getId(),
                item.getStudent().getId(),
                item.getStudent().getStudentNo(),
                item.getStudent().getName(),
                item.getCourse().getId(),
                item.getCourse().getCourseNo(),
                item.getCourse().getName(),
                item.getScore(),
                item.getSemester(),
                item.getTeacher() == null ? null : item.getTeacher().getId(),
                item.getTeacher() == null ? null : item.getTeacher().getRealName()
        );
    }
}
