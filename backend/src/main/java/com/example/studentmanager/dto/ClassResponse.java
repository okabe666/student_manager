package com.example.studentmanager.dto;

import com.example.studentmanager.entity.StudentClass;

public record ClassResponse(Long id, String name, String major, String grade, String headTeacher) {
    public static ClassResponse from(StudentClass item) {
        return new ClassResponse(item.getId(), item.getName(), item.getMajor(), item.getGrade(), item.getHeadTeacher());
    }
}
