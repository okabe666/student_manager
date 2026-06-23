package com.example.studentmanager.service;

import com.example.studentmanager.entity.OperationLog;
import com.example.studentmanager.entity.OperationType;
import com.example.studentmanager.repository.OperationLogRepository;
import com.example.studentmanager.security.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OperationLogService {
    private final OperationLogRepository operationLogRepository;

    public void record(OperationType type, String module, String content, HttpServletRequest request) {
        OperationLog log = new OperationLog();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser loginUser) {
            log.setUsername(loginUser.getUsername());
            log.setRealName(loginUser.getRealName());
        }
        log.setOperationType(type);
        log.setModule(module);
        log.setContent(content);
        log.setIpAddress(resolveIp(request));
        operationLogRepository.save(log);
    }

    private String resolveIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
