package com.example.studentmanager.dto;

import java.math.BigDecimal;

public record DashboardStats(
        long users,
        long students,
        long classes,
        long courses,
        long scores,
        long majors,
        long averageClassSize,
        long averageScoresPerStudent,
        String studentNo,
        String className,
        long personalCourses,
        BigDecimal personalAverage,
        long teacherCourses,
        long teacherScoreRecords
) {
}
