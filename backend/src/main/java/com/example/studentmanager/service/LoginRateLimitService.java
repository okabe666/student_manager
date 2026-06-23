package com.example.studentmanager.service;

import com.example.studentmanager.exception.BusinessException;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginRateLimitService {
    private final StringRedisTemplate redisTemplate;

    @Value("${app.security.login-max-failures:5}")
    private int maxFailures;

    @Value("${app.security.login-lock-minutes:5}")
    private int lockMinutes;

    public void check(String username, String ip) {
        String key = key(username, ip);
        String value = redisTemplate.opsForValue().get(key);
        if (value != null && Integer.parseInt(value) >= maxFailures) {
            throw new BusinessException("登录失败次数过多，请" + lockMinutes + "分钟后再试");
        }
    }

    public void recordFailure(String username, String ip) {
        String key = key(username, ip);
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, Duration.ofMinutes(lockMinutes));
        }
    }

    public void clear(String username, String ip) {
        redisTemplate.delete(key(username, ip));
    }

    private String key(String username, String ip) {
        return "student-manager:login-fail:" + username + ":" + ip;
    }
}
