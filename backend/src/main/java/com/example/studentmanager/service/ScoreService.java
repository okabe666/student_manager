package com.example.studentmanager.service;

import com.example.studentmanager.dto.ScoreRequest;
import com.example.studentmanager.dto.ScoreResponse;
import com.example.studentmanager.entity.OperationType;
import com.example.studentmanager.entity.Role;
import com.example.studentmanager.entity.Score;
import com.example.studentmanager.security.LoginUser;
import com.example.studentmanager.exception.ResourceNotFoundException;
import com.example.studentmanager.repository.CourseRepository;
import com.example.studentmanager.repository.ScoreRepository;
import com.example.studentmanager.repository.StudentRepository;
import com.example.studentmanager.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ScoreService {
    private final ScoreRepository scoreRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final OperationLogService operationLogService;

    @Transactional(readOnly = true)
    public List<ScoreResponse> list(Long studentId, String semester) {
        if (currentUserService.hasRole(Role.STUDENT)) {
            Long userId = currentUserService.requireLoginUser().getId();
            return studentRepository.findByUserId(userId)
                    .map(student -> scoreRepository.findByStudentId(student.getId()).stream().map(ScoreResponse::from).toList())
                    .orElse(List.of());
        }
        Specification<Score> spec = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (studentId != null) {
                predicates.add(builder.equal(root.get("student").get("id"), studentId));
            }
            if (semester != null && !semester.isBlank()) {
                predicates.add(builder.like(root.get("semester"), "%" + semester.trim() + "%"));
            }
            if (currentUserService.hasRole(Role.TEACHER)) {
                predicates.add(builder.equal(root.get("course").get("teacher").get("id"), currentUserService.requireLoginUser().getId()));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return scoreRepository.findAll(spec).stream().map(ScoreResponse::from).toList();
    }

    @Transactional
    public ScoreResponse create(ScoreRequest request, HttpServletRequest servletRequest) {
        LoginUser loginUser = currentUserService.requireLoginUser();
        Score item = new Score();
        apply(item, request);
        ensureTeacherCanMaintain(item);
        item.setTeacher(userRepository.findById(loginUser.getId()).orElse(null));
        Score saved = scoreRepository.save(item);
        operationLogService.record(OperationType.CREATE, "成绩管理", "新增成绩：" + saved.getStudent().getStudentNo(), servletRequest);
        return ScoreResponse.from(saved);
    }

    @Transactional
    public ScoreResponse update(Long id, ScoreRequest request, HttpServletRequest servletRequest) {
        Score item = scoreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("成绩不存在"));
        apply(item, request);
        ensureTeacherCanMaintain(item);
        Score saved = scoreRepository.save(item);
        operationLogService.record(OperationType.UPDATE, "成绩管理", "修改成绩：" + saved.getStudent().getStudentNo(), servletRequest);
        return ScoreResponse.from(saved);
    }

    @Transactional
    public void delete(Long id, HttpServletRequest servletRequest) {
        Score item = scoreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("成绩不存在"));
        scoreRepository.delete(item);
        operationLogService.record(OperationType.DELETE, "成绩管理", "删除成绩：" + item.getStudent().getStudentNo(), servletRequest);
    }

    private void apply(Score item, ScoreRequest request) {
        item.setStudent(studentRepository.findById(request.studentId()).orElseThrow(() -> new ResourceNotFoundException("学生不存在")));
        item.setCourse(courseRepository.findById(request.courseId()).orElseThrow(() -> new ResourceNotFoundException("课程不存在")));
        item.setScore(request.score());
        item.setSemester(request.semester());
    }

    private void ensureTeacherCanMaintain(Score item) {
        if (!currentUserService.hasRole(Role.TEACHER)) {
            return;
        }
        Long loginUserId = currentUserService.requireLoginUser().getId();
        if (item.getCourse().getTeacher() == null || !loginUserId.equals(item.getCourse().getTeacher().getId())) {
            throw new AccessDeniedException("只能维护本人授课课程的成绩");
        }
    }
}
