package com.kvk.backend.security;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis-based token blacklist для инвалидации JWT при logout.
 * Хранит JTI (JWT ID) с TTL = оставшееся время жизни токена.
 */
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Добавить JTI токена в blacklist с заданным TTL.
     */
    public void blacklist(String jti, long ttlSeconds) {
        try {
            redisTemplate.opsForValue().set("bl:" + jti, "blacklisted", ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            System.err.println("Redis is down! Could not blacklist token: " + e.getMessage());
        }
    }

    /**
     * Проверить, находится ли JTI в blacklist.
     */
    public boolean isBlacklisted(String jti) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey("bl:" + jti));
        } catch (Exception e) {
            System.err.println("Redis is down! Verification failed (Fail Open): " + e.getMessage());
            return false; // Fail Open: Assume not blacklisted if Redis is down
        }
    }
}
