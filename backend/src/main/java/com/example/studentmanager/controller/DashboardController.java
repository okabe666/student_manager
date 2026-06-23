package com.example.studentmanager.controller;

import com.example.studentmanager.dto.ApiResponse;
import com.example.studentmanager.dto.DashboardStats;
import com.example.studentmanager.entity.Role;
import com.example.studentmanager.entity.Student;
import com.example.studentmanager.repository.CourseRepository;
import com.example.studentmanager.repository.ScoreRepository;
import com.example.studentmanager.repository.StudentClassRepository;
import com.example.studentmanager.repository.StudentRepository;
import com.example.studentmanager.repository.UserRepository;
import com.example.studentmanager.service.CurrentUserService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final StudentClassRepository classRepository;
    private final CourseRepository courseRepository;
    private final ScoreRepository scoreRepository;
    private final CurrentUserService currentUserService;

    @GetMapping("/stats")
    @Transactional(readOnly = true)
    public ApiResponse<DashboardStats> stats() {
        var loginUser = currentUserService.requireLoginUser();
        if (loginUser.getRole() == Role.STUDENT) {
            return ApiResponse.ok(studentStats(loginUser.getId()));
        }
        if (loginUser.getRole() == Role.TEACHER) {
            return ApiResponse.ok(teacherStats(loginUser.getId()));
        }
        return ApiResponse.ok(adminStats());
    }

    private DashboardStats adminStats() {
        long students = studentRepository.count();
        long classes = classRepository.count();
        long scores = scoreRepository.count();
        long majors = classRepository.findAll().stream().map(item -> item.getMajor()).distinct().count();
        return new DashboardStats(
                userRepository.count(),
                students,
                classes,
                courseRepository.count(),
                scores,
                majors,
                classes == 0 ? 0 : Math.round((double) students / classes),
                students == 0 ? 0 : Math.round((double) scores / students),
                null,
                null,
                0,
                BigDecimal.ZERO,
                0,
                0
        );
    }

    private DashboardStats teacherStats(Long teacherId) {
        long courses = courseRepository.findAll().stream()
                .filter(course -> course.getTeacher() != null && teacherId.equals(course.getTeacher().getId()))
                .count();
        long scoreRecords = scoreRepository.findAll().stream()
                .filter(score -> score.getTeacher() != null && teacherId.equals(score.getTeacher().getId()))
                .count();
        long students = studentRepository.count();
        long classes = classRepository.count();
        return new DashboardStats(
                0,
                students,
                classes,
                courses,
                scoreRecords,
                classRepository.findAll().stream().map(item -> item.getMajor()).distinct().count(),
                classes == 0 ? 0 : Math.round((double) students / classes),
                students == 0 ? 0 : Math.round((double) scoreRecords / students),
                null,
                null,
                0,
                BigDecimal.ZERO,
                courses,
                scoreRecords
        );
    }

    private DashboardStats studentStats(Long userId) {
        Student student = studentRepository.findByUserId(userId).orElse(null);
        if (student == null) {
            return new DashboardStats(0, 0, 0, 0, 0, 0, 0, 0, null, null, 0, BigDecimal.ZERO, 0, 0);
        }
        var scores = scoreRepository.findByStudentId(student.getId());
        BigDecimal average = scores.isEmpty()
                ? BigDecimal.ZERO
                : scores.stream()
                .map(score -> score.getScore())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);
        return new DashboardStats(
                0,
                1,
                1,
                scores.stream().map(score -> score.getCourse().getId()).distinct().count(),
                scores.size(),
                0,
                0,
                0,
                student.getStudentNo(),
                student.getStudentClass() == null ? "" : student.getStudentClass().getName(),
                scores.stream().map(score -> score.getCourse().getId()).distinct().count(),
                average,
                0,
                0
        );
    }
}
