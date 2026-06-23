package com.example.studentmanager.dto;

import com.example.studentmanager.entity.Gender;
import com.example.studentmanager.entity.Student;
import java.time.LocalDate;

public record StudentResponse(
        Long id,
        String studentNo,
        String name,
        Gender gender,
        LocalDate birthday,
        String phone,
        String email,
        String enrollmentYear,
        Long classId,
        String className,
        Long userId,
        String username
) {
    public static StudentResponse from(Student item) {
        return new StudentResponse(
                item.getId(),
                item.getStudentNo(),
                item.getName(),
                item.getGender(),
                item.getBirthday(),
                item.getPhone(),
                item.getEmail(),
                item.getEnrollmentYear(),
                item.getStudentClass() == null ? null : item.getStudentClass().getId(),
                item.getStudentClass() == null ? null : item.getStudentClass().getName(),
                item.getUser() == null ? null : item.getUser().getId(),
                item.getUser() == null ? null : item.getUser().getUsername()
        );
    }
}
