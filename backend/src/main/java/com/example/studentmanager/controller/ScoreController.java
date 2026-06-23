package com.example.studentmanager.controller;

import com.example.studentmanager.dto.ApiResponse;
import com.example.studentmanager.dto.ScoreRequest;
import com.example.studentmanager.dto.ScoreResponse;
import com.example.studentmanager.service.ScoreService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
public class ScoreController {
    private final ScoreService scoreService;

    @GetMapping
    public ApiResponse<List<ScoreResponse>> list(@RequestParam(required = false) Long studentId, @RequestParam(required = false) String semester) {
        return ApiResponse.ok(scoreService.list(studentId, semester));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<ScoreResponse> create(@Valid @RequestBody ScoreRequest request, HttpServletRequest servletRequest) {
        return ApiResponse.ok(scoreService.create(request, servletRequest));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ApiResponse<ScoreResponse> update(@PathVariable Long id, @Valid @RequestBody ScoreRequest request, HttpServletRequest servletRequest) {
        return ApiResponse.ok(scoreService.update(id, request, servletRequest));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest servletRequest) {
        scoreService.delete(id, servletRequest);
        return ApiResponse.ok(null);
    }
}
