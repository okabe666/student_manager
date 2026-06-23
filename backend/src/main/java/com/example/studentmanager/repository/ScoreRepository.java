package com.example.studentmanager.repository;

import com.example.studentmanager.entity.Score;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ScoreRepository extends JpaRepository<Score, Long>, JpaSpecificationExecutor<Score> {
    List<Score> findByStudentId(Long studentId);
}
