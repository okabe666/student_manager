package com.example.studentmanager.config;

import com.example.studentmanager.entity.Course;
import com.example.studentmanager.entity.Gender;
import com.example.studentmanager.entity.Role;
import com.example.studentmanager.entity.Score;
import com.example.studentmanager.entity.Student;
import com.example.studentmanager.entity.StudentClass;
import com.example.studentmanager.entity.User;
import com.example.studentmanager.entity.UserStatus;
import com.example.studentmanager.repository.CourseRepository;
import com.example.studentmanager.repository.ScoreRepository;
import com.example.studentmanager.repository.StudentClassRepository;
import com.example.studentmanager.repository.StudentRepository;
import com.example.studentmanager.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private static final int STUDENTS_PER_CLASS = 50;
    private static final Random RANDOM = new Random(20260623);

    private final UserRepository userRepository;
    private final StudentClassRepository classRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final ScoreRepository scoreRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        ensureBaseUsers();
        if (studentRepository.count() >= 500 && classRepository.findAll().stream().noneMatch(item -> item.getName().contains("2301"))) {
            return;
        }
        resetDemoData();
        seedDemoData();
    }

    private void ensureBaseUsers() {
        ensureUser("admin", "Admin@123456", "系统管理员", Role.ADMIN);
        ensureUser("teacher", "Teacher@123456", "王老师", Role.TEACHER);
        ensureUser("student", "Student@123456", "白希", Role.STUDENT);
    }

    private void seedDemoData() {
        User teacher = userRepository.findByUsername("teacher").orElseThrow();
        User studentUser = userRepository.findByUsername("student").orElseThrow();

        String[] majors = {
                "软件工程",
                "计算机科学与技术",
                "人工智能",
                "智能科学与技术",
                "电子信息工程",
                "自动化",
                "测控技术与仪器",
                "物联网工程",
                "应用物理学"
        };

        List<StudentClass> classes = new ArrayList<>();
        for (String major : majors) {
            for (int index = 1; index <= 2; index++) {
                StudentClass item = new StudentClass();
                item.setName(major + index + "班");
                item.setMajor(major);
                item.setGrade("2021-2025");
                item.setHeadTeacher(teacher.getRealName());
                classes.add(classRepository.save(item));
            }
        }

        List<Course> courses = seedCourses(teacher);
        int sequence = 1;
        boolean whiteXiAssigned = false;
        for (StudentClass studentClass : classes) {
            for (int i = 1; i <= STUDENTS_PER_CLASS; i++) {
                int year = 2021 + (sequence - 1) % 5;
                Student student = new Student();
                student.setStudentNo(year + String.format("%04d", sequence));
                student.setName(whiteXiAssigned ? randomName(sequence) : "白希");
                student.setGender(whiteXiAssigned && sequence % 2 == 0 ? Gender.FEMALE : Gender.MALE);
                student.setBirthday(LocalDate.of(2002 + (sequence % 5), 1 + (sequence % 12), 1 + (sequence % 27)));
                student.setPhone("138" + String.format("%08d", sequence));
                student.setEmail("student" + sequence + "@example.com");
                student.setEnrollmentYear(String.valueOf(year));
                student.setStudentClass(studentClass);
                if (!whiteXiAssigned) {
                    student.setUser(studentUser);
                    whiteXiAssigned = true;
                }
                Student saved = studentRepository.save(student);

                for (int c = 0; c < Math.min(3, courses.size()); c++) {
                    Score score = new Score();
                    score.setStudent(saved);
                    score.setCourse(courses.get((sequence + c) % courses.size()));
                    score.setScore(BigDecimal.valueOf(60 + RANDOM.nextInt(38) + RANDOM.nextInt(100) / 100.0).setScale(2, java.math.RoundingMode.HALF_UP));
                    score.setSemester(year + "-" + (year + 1) + "-1");
                    score.setTeacher(teacher);
                    scoreRepository.save(score);
                }
                sequence++;
            }
        }
    }

    private List<Course> seedCourses(User teacher) {
        String[][] courseData = {
                {"CS101", "程序设计基础"},
                {"CS102", "Java程序设计"},
                {"CS201", "数据结构"},
                {"CS202", "数据库原理"},
                {"CS301", "软件工程导论"},
                {"AI201", "人工智能基础"},
                {"DS201", "数据分析与可视化"},
                {"EE201", "电子信息工程基础"}
        };
        List<Course> courses = new ArrayList<>();
        for (int i = 0; i < courseData.length; i++) {
            Course course = new Course();
            course.setCourseNo(courseData[i][0]);
            course.setName(courseData[i][1]);
            course.setCredit(BigDecimal.valueOf(i % 3 == 0 ? 2.5 : 3.0));
            course.setTeacher(teacher);
            courses.add(courseRepository.save(course));
        }
        return courses;
    }

    private void resetDemoData() {
        scoreRepository.deleteAll();
        studentRepository.deleteAll();
        courseRepository.deleteAll();
        classRepository.deleteAll();
    }

    private void ensureUser(String username, String password, String realName, Role role) {
        User user = userRepository.findByUsername(username).orElseGet(User::new);
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setRole(role);
        user.setStatus(UserStatus.ENABLED);
        userRepository.save(user);
    }

    private String randomName(int sequence) {
        String[] surnames = {"王", "李", "张", "刘", "陈", "杨", "赵", "黄", "周", "吴", "徐", "孙", "胡", "朱", "高", "林", "何", "郭", "马", "罗", "梁", "宋", "郑", "谢", "韩", "唐", "冯", "于", "董", "萧", "程", "曹", "袁", "邓", "许", "傅", "沈", "曾", "彭", "吕", "苏", "卢", "蒋", "蔡", "贾", "丁", "魏", "薛", "叶", "阎"};
        String[] given = {"子涵", "梓萱", "宇轩", "雨桐", "浩然", "欣怡", "一诺", "思源", "明轩", "诗涵", "佳琪", "博文", "嘉怡", "俊杰", "梦瑶", "晨曦", "若曦", "天佑", "文博", "雅婷", "志远", "书瑶", "泽宇", "可欣", "睿哲", "语嫣", "沐阳", "星辰", "景行", "知夏", "清扬", "云舒", "安然", "予墨", "南风", "嘉言", "昕然", "承泽", "念初", "亦辰"};
        return surnames[sequence % surnames.length] + given[(sequence * 7) % given.length];
    }
}
