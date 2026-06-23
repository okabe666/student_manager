package com.example.studentmanager.service;

import com.example.studentmanager.dto.ClassRequest;
import com.example.studentmanager.dto.ClassResponse;
import com.example.studentmanager.entity.OperationType;
import com.example.studentmanager.entity.StudentClass;
import com.example.studentmanager.exception.BusinessException;
import com.example.studentmanager.exception.ResourceNotFoundException;
import com.example.studentmanager.repository.StudentClassRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClassService {
    private final StudentClassRepository classRepository;
    private final OperationLogService operationLogService;

    public List<ClassResponse> list() {
        return classRepository.findAll().stream().map(ClassResponse::from).toList();
    }

    @Transactional
    public ClassResponse create(ClassRequest request, HttpServletRequest servletRequest) {
        if (classRepository.existsByName(request.name())) {
            throw new BusinessException("班级名称已存在");
        }
        StudentClass item = new StudentClass();
        apply(item, request);
        StudentClass saved = classRepository.save(item);
        operationLogService.record(OperationType.CREATE, "班级管理", "新增班级：" + saved.getName(), servletRequest);
        return ClassResponse.from(saved);
    }

    @Transactional
    public ClassResponse update(Long id, ClassRequest request, HttpServletRequest servletRequest) {
        StudentClass item = classRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("班级不存在"));
        apply(item, request);
        StudentClass saved = classRepository.save(item);
        operationLogService.record(OperationType.UPDATE, "班级管理", "修改班级：" + saved.getName(), servletRequest);
        return ClassResponse.from(saved);
    }

    @Transactional
    public void delete(Long id, HttpServletRequest servletRequest) {
        StudentClass item = classRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("班级不存在"));
        classRepository.delete(item);
        operationLogService.record(OperationType.DELETE, "班级管理", "删除班级：" + item.getName(), servletRequest);
    }

    private void apply(StudentClass item, ClassRequest request) {
        item.setName(request.name());
        item.setMajor(request.major());
        item.setGrade(request.grade());
        item.setHeadTeacher(request.headTeacher());
    }
}
