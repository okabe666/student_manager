package com.example.studentmanager.service;

import com.example.studentmanager.dto.StudentRequest;
import com.example.studentmanager.dto.StudentResponse;
import com.example.studentmanager.entity.OperationType;
import com.example.studentmanager.entity.Role;
import com.example.studentmanager.entity.Student;
import com.example.studentmanager.exception.BusinessException;
import com.example.studentmanager.exception.ResourceNotFoundException;
import com.example.studentmanager.repository.StudentClassRepository;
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
public class StudentService {
    private final StudentRepository studentRepository;
    private final StudentClassRepository classRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final OperationLogService operationLogService;

    @Transactional(readOnly = true)
    public List<StudentResponse> list(String keyword, Long classId) {
        if (currentUserService.hasRole(Role.STUDENT)) {
            Long userId = currentUserService.requireLoginUser().getId();
            return studentRepository.findByUserId(userId).stream().map(StudentResponse::from).toList();
        }
        Specification<Student> spec = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (keyword != null && !keyword.isBlank()) {
                String like = "%" + keyword.trim() + "%";
                predicates.add(builder.or(builder.like(root.get("name"), like), builder.like(root.get("studentNo"), like)));
            }
            if (classId != null) {
                predicates.add(builder.equal(root.get("studentClass").get("id"), classId));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return studentRepository.findAll(spec).stream().map(StudentResponse::from).toList();
    }

    @Transactional
    public StudentResponse create(StudentRequest request, HttpServletRequest servletRequest) {
        if (studentRepository.existsByStudentNo(request.studentNo())) {
            throw new BusinessException("学号已存在");
        }
        Student item = new Student();
        apply(item, request);
        Student saved = studentRepository.save(item);
        operationLogService.record(OperationType.CREATE, "学生管理", "新增学生：" + saved.getStudentNo(), servletRequest);
        return StudentResponse.from(saved);
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request, HttpServletRequest servletRequest) {
        Student item = studentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("学生不存在"));
        apply(item, request);
        Student saved = studentRepository.save(item);
        operationLogService.record(OperationType.UPDATE, "学生管理", "修改学生：" + saved.getStudentNo(), servletRequest);
        return StudentResponse.from(saved);
    }

    @Transactional
    public void delete(Long id, HttpServletRequest servletRequest) {
        Student item = studentRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("学生不存在"));
        studentRepository.delete(item);
        operationLogService.record(OperationType.DELETE, "学生管理", "删除学生：" + item.getStudentNo(), servletRequest);
    }

    private void apply(Student item, StudentRequest request) {
        item.setStudentNo(request.studentNo());
        item.setName(request.name());
        item.setGender(request.gender());
        item.setBirthday(request.birthday());
        item.setPhone(request.phone());
        item.setEmail(request.email());
        item.setEnrollmentYear(request.enrollmentYear());
        item.setStudentClass(request.classId() == null ? null : classRepository.findById(request.classId()).orElseThrow(() -> new ResourceNotFoundException("班级不存在")));
        item.setUser(request.userId() == null ? null : userRepository.findById(request.userId()).orElseThrow(() -> new ResourceNotFoundException("关联用户不存在")));
    }
}
