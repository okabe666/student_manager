package com.example.studentmanager.service;

import com.example.studentmanager.entity.Role;
import com.example.studentmanager.security.LoginUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    public LoginUser requireLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
            throw new AccessDeniedException("未登录");
        }
        return loginUser;
    }

    public boolean hasRole(Role role) {
        return requireLoginUser().getRole() == role;
    }
}
