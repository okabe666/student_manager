package com.example.studentmanager.service;

import com.example.studentmanager.dto.UserRequest;
import com.example.studentmanager.dto.UserResponse;
import com.example.studentmanager.entity.OperationType;
import com.example.studentmanager.entity.User;
import com.example.studentmanager.entity.UserStatus;
import com.example.studentmanager.exception.BusinessException;
import com.example.studentmanager.exception.ResourceNotFoundException;
import com.example.studentmanager.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OperationLogService operationLogService;

    public List<UserResponse> list() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse create(UserRequest request, HttpServletRequest servletRequest) {
        if (userRepository.existsByUsername(request.username())) {
            throw new BusinessException("用户名已存在");
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new BusinessException("创建用户时密码不能为空");
        }
        User user = new User();
        apply(user, request);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        User saved = userRepository.save(user);
        operationLogService.record(OperationType.CREATE, "用户管理", "新增用户：" + saved.getUsername(), servletRequest);
        return UserResponse.from(saved);
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request, HttpServletRequest servletRequest) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        userRepository.findByUsername(request.username())
                .filter(found -> !found.getId().equals(id))
                .ifPresent(found -> {
                    throw new BusinessException("用户名已存在");
                });
        apply(user, request);
        if (request.password() != null && !request.password().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        User saved = userRepository.save(user);
        operationLogService.record(OperationType.UPDATE, "用户管理", "修改用户：" + saved.getUsername(), servletRequest);
        return UserResponse.from(saved);
    }

    @Transactional
    public void delete(Long id, HttpServletRequest servletRequest) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        userRepository.delete(user);
        operationLogService.record(OperationType.DELETE, "用户管理", "删除用户：" + user.getUsername(), servletRequest);
    }

    private void apply(User user, UserRequest request) {
        user.setUsername(request.username());
        user.setRealName(request.realName());
        user.setRole(request.role());
        user.setStatus(request.status() == null ? UserStatus.ENABLED : request.status());
    }
}
