package com.example.studentmanager.controller;

import com.example.studentmanager.service.ExportService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ExportController {
    private final ExportService exportService;

    @GetMapping("/students")
    public ResponseEntity<byte[]> students(HttpServletRequest request) {
        return exportService.exportStudents(request);
    }

    @GetMapping("/classes")
    public ResponseEntity<byte[]> classes(HttpServletRequest request) {
        return exportService.exportClasses(request);
    }

    @GetMapping("/courses")
    public ResponseEntity<byte[]> courses(HttpServletRequest request) {
        return exportService.exportCourses(request);
    }

    @GetMapping("/scores")
    public ResponseEntity<byte[]> scores(HttpServletRequest request) {
        return exportService.exportScores(request);
    }

    @GetMapping("/users")
    public ResponseEntity<byte[]> users(HttpServletRequest request) {
        return exportService.exportUsers(request);
    }

    @GetMapping("/logs")
    public ResponseEntity<byte[]> logs(HttpServletRequest request) {
        return exportService.exportLogs(request);
    }
}
