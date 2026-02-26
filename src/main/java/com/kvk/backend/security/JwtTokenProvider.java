package com.kvk.backend.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * JWT Token Provider — генерация, валидация и парсинг JWT токенов.
 * Поддерживает: access token, refresh token, signup token (для OAuth2).
 * Токены содержат JTI для поддержки blacklist при logout.
 */
@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-token-expiration}")
    private long accessTokenExpirationS;

    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshTokenExpirationS;

    private final TokenBlacklistService tokenBlacklistService;

    private SecretKey key;

    @PostConstruct
    public void init() {
        if (jwtSecret.length() < 64) {
            throw new IllegalArgumentException(
                    "JWT Secret is too short, must be at least 64 characters for HS512");
        }
        this.key = Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Генерация access token с JTI, email и ролью.
     */
    public String generateAccessToken(UUID userId, String email, String role) {
        String jti = UUID.randomUUID().toString();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpirationS * 1000);

        var builder = Jwts.builder()
                .id(jti)
                .subject(userId.toString())
                .claim("email", email)
                .claim("jti", jti)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key);

        if (role != null) {
            builder.claim("role", role);
            builder.claim("authorities", List.of("ROLE_" + role));
        }

        return builder.compact();
    }

    /**
     * Генерация refresh token.
     */
    public String generateRefreshToken(UUID userId) {
        String jti = UUID.randomUUID().toString();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenExpirationS * 1000);

        return Jwts.builder()
                .id(jti)
                .subject(userId.toString())
                .claim("jti", jti)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * Генерация signup token для OAuth2 регистрации (10 минут).
     */
    public String generateSignupToken(String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + 600 * 1000); // 10 minutes

        return Jwts.builder()
                .subject(email)
                .claim("type", "signup")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * Валидация signup token.
     */
    public boolean validateSignupToken(String token) {
        try {
            Claims claims = parseClaims(token);
            return "signup".equals(claims.get("type"));
        } catch (Exception ex) {
            return false;
        }
    }

    /**
     * Получить email из signup token.
     */
    public String getEmailFromSignupToken(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Валидация токена с проверкой blacklist.
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);

            // Check blacklist
            String jti = claims.getId();
            if (jti != null && tokenBlacklistService.isBlacklisted(jti)) {
                return false;
            }
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Извлечение User ID из токена.
     */
    public UUID getUserIdFromToken(String token) {
        Claims claims = parseClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    /**
     * Извлечение JTI из токена.
     */
    public String getJtiFromToken(String token) {
        return parseClaims(token).getId();
    }

    /**
     * Извлечение даты истечения токена.
     */
    public Date getExpirationDateFromToken(String token) {
        return parseClaims(token).getExpiration();
    }

    /**
     * Извлечение email из токена.
     */
    public String getEmailFromToken(String token) {
        return (String) parseClaims(token).get("email");
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
