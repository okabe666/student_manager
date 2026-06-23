package com.example.studentmanager.repository;

import com.example.studentmanager.entity.Student;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {
    Optional<Student> findByUserId(Long userId);

    boolean existsByStudentNo(String studentNo);
}
