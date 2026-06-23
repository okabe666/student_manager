package com.example.studentmanager.service;

import com.example.studentmanager.dto.CourseRequest;
import com.example.studentmanager.dto.CourseResponse;
import com.example.studentmanager.entity.Course;
import com.example.studentmanager.entity.OperationType;
import com.example.studentmanager.entity.Role;
import com.example.studentmanager.exception.BusinessException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ScoreRepository scoreRepository;
    private final CurrentUserService currentUserService;
    private final OperationLogService operationLogService;

    @Transactional(readOnly = true)
    public List<CourseResponse> list(String keyword) {
        if (currentUserService.hasRole(Role.STUDENT)) {
            Long userId = currentUserService.requireLoginUser().getId();
            return studentRepository.findByUserId(userId)
                    .map(student -> scoreRepository.findByStudentId(student.getId()).stream()
                            .map(score -> score.getCourse())
                            .distinct()
                            .filter(course -> keyword == null || keyword.isBlank()
                                    || course.getName().contains(keyword.trim())
                                    || course.getCourseNo().contains(keyword.trim()))
                            .map(CourseResponse::from)
                            .toList())
                    .orElse(List.of());
        }
        Long teacherId = null;
        if (currentUserService.hasRole(Role.TEACHER)) {
            teacherId = currentUserService.requireLoginUser().getId();
        }
        Long finalTeacherId = teacherId;
        Specification<Course> spec = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(builder.or(builder.like(root.get("name"), like), builder.like(root.get("courseNo"), like)));
            }
            if (finalTeacherId != null) {
                predicates.add(builder.equal(root.get("teacher").get("id"), finalTeacherId));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return courseRepository.findAll(spec).stream().map(CourseResponse::from).toList();
    }

    @Transactional
    public CourseResponse create(CourseRequest request, HttpServletRequest servletRequest) {
        if (courseRepository.existsByCourseNo(request.courseNo())) {
            throw new BusinessException("课程编号已存在");
        }
        Course item = new Course();
        apply(item, request);
        Course saved = courseRepository.save(item);
        operationLogService.record(OperationType.CREATE, "课程管理", "新增课程：" + saved.getCourseNo(), servletRequest);
        return CourseResponse.from(saved);
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request, HttpServletRequest servletRequest) {
        Course item = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("课程不存在"));
        apply(item, request);
        Course saved = courseRepository.save(item);
        operationLogService.record(OperationType.UPDATE, "课程管理", "修改课程：" + saved.getCourseNo(), servletRequest);
        return CourseResponse.from(saved);
    }

    @Transactional
    public void delete(Long id, HttpServletRequest servletRequest) {
        Course item = courseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("课程不存在"));
        courseRepository.delete(item);
        operationLogService.record(OperationType.DELETE, "课程管理", "删除课程：" + item.getCourseNo(), servletRequest);
    }

    private void apply(Course item, CourseRequest request) {
        item.setCourseNo(request.courseNo());
        item.setName(request.name());
        item.setCredit(request.credit());
        item.setTeacher(request.teacherId() == null ? null : userRepository.findById(request.teacherId())
                .filter(user -> user.getRole() == Role.TEACHER || user.getRole() == Role.ADMIN)
                .orElseThrow(() -> new ResourceNotFoundException("任课教师不存在")));
    }
}
