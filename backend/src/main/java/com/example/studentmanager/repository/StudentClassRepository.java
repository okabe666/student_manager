package com.example.studentmanager.repository;

import com.example.studentmanager.entity.StudentClass;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentClassRepository extends JpaRepository<StudentClass, Long> {
    boolean existsByName(String name);
}
