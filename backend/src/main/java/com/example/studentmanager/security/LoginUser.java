package com.example.studentmanager.security;

import com.example.studentmanager.entity.Role;
import com.example.studentmanager.entity.User;
import com.example.studentmanager.entity.UserStatus;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class LoginUser implements UserDetails, Serializable {
    private static final long serialVersionUID = 1L;

    private final User user;

    public LoginUser(User user) {
        this.user = user;
    }

    public Long getId() {
        return user.getId();
    }

    public String getRealName() {
        return user.getRealName();
    }

    public Role getRole() {
        return user.getRole();
    }

    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isEnabled() {
        return user.getStatus() == UserStatus.ENABLED;
    }
}
