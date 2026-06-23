package com.example.studentmanager.service;

import com.example.studentmanager.dto.ScoreResponse;
import com.example.studentmanager.dto.StudentResponse;
import com.example.studentmanager.entity.OperationLog;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExportService {
    private final StudentService studentService;
    private final ClassService classService;
    private final CourseService courseService;
    private final UserService userService;
    private final ScoreService scoreService;
    private final OperationLogService operationLogService;
    private final com.example.studentmanager.repository.OperationLogRepository operationLogRepository;

    public ResponseEntity<byte[]> exportStudents(HttpServletRequest request) {
        StringBuilder csv = new StringBuilder("\uFEFF学号,姓名,性别,班级,手机号,邮箱,入学年份\n");
        for (StudentResponse item : studentService.list(null, null)) {
            csv.append(row(item.studentNo(), item.name(), genderText(item.gender()), item.className(), item.phone(), item.email(), item.enrollmentYear()));
        }
        operationLogService.record(com.example.studentmanager.entity.OperationType.EXPORT, "数据导出", "导出学生列表", request);
        return csv("students.csv", csv);
    }

    public ResponseEntity<byte[]> exportClasses(HttpServletRequest request) {
        StringBuilder csv = new StringBuilder("\uFEFF班级名称,专业,年级,班主任\n");
        for (var item : classService.list()) {
            csv.append(row(item.name(), item.major(), item.grade(), item.headTeacher()));
        }
        operationLogService.record(com.example.studentmanager.entity.OperationType.EXPORT, "数据导出", "导出班级列表", request);
        return csv("classes.csv", csv);
    }

    public ResponseEntity<byte[]> exportCourses(HttpServletRequest request) {
        StringBuilder csv = new StringBuilder("\uFEFF课程编号,课程名称,学分,任课教师\n");
        for (var item : courseService.list(null)) {
            csv.append(row(item.courseNo(), item.name(), String.valueOf(item.credit()), item.teacherName()));
        }
        operationLogService.record(com.example.studentmanager.entity.OperationType.EXPORT, "数据导出", "导出课程列表", request);
        return csv("courses.csv", csv);
    }

    public ResponseEntity<byte[]> exportScores(HttpServletRequest request) {
        StringBuilder csv = new StringBuilder("\uFEFF学号,姓名,课程编号,课程名称,成绩,学期,录入教师\n");
        for (ScoreResponse item : scoreService.list(null, null)) {
            csv.append(row(item.studentNo(), item.studentName(), item.courseNo(), item.courseName(), String.valueOf(item.score()), item.semester(), item.teacherName()));
        }
        operationLogService.record(com.example.studentmanager.entity.OperationType.EXPORT, "数据导出", "导出成绩列表", request);
        return csv("scores.csv", csv);
    }

    public ResponseEntity<byte[]> exportUsers(HttpServletRequest request) {
        StringBuilder csv = new StringBuilder("\uFEFF用户名,姓名,角色,状态,最后登录时间,创建时间\n");
        for (var item : userService.list()) {
            csv.append(row(item.username(), item.realName(), String.valueOf(item.role()), String.valueOf(item.status()), String.valueOf(item.lastLoginAt()), String.valueOf(item.createdAt())));
        }
        operationLogService.record(com.example.studentmanager.entity.OperationType.EXPORT, "数据导出", "导出用户列表", request);
        return csv("users.csv", csv);
    }

    public ResponseEntity<byte[]> exportLogs(HttpServletRequest request) {
        StringBuilder csv = new StringBuilder("\uFEFF时间,用户名,姓名,操作类型,模块,内容,IP\n");
        for (OperationLog item : operationLogRepository.findAll()) {
            csv.append(row(String.valueOf(item.getCreatedAt()), item.getUsername(), item.getRealName(), String.valueOf(item.getOperationType()), item.getModule(), item.getContent(), item.getIpAddress()));
        }
        operationLogService.record(com.example.studentmanager.entity.OperationType.EXPORT, "数据导出", "导出操作日志", request);
        return csv("logs.csv", csv);
    }

    private ResponseEntity<byte[]> csv(String filename, StringBuilder csv) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build());
        return ResponseEntity.ok().headers(headers).body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String row(String... values) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append('"').append(values[i] == null ? "" : values[i].replace("\"", "\"\"")).append('"');
        }
        return builder.append('\n').toString();
    }

    private String genderText(com.example.studentmanager.entity.Gender gender) {
        if (gender == null) {
            return "";
        }
        return gender == com.example.studentmanager.entity.Gender.MALE ? "男" : "女";
    }
}
