package com.example.famaauth.security;

import com.example.famaauth.model.entity.RefreshToken;
import com.example.famaauth.model.entity.User;
import com.example.famaauth.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtConfig jwtConfig;

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.secret}")  // ← must be here
    private String secret;

    @PostConstruct
    public void init() {
        log.info("AUTH secret={}", secret.substring(0, 10));
    }

    public String generateAccessToken(User user) {
        return generateToken(user, jwtConfig.getAccessTokenExpiration());
    }

    public String generateToken(User user, long expirationSeconds) {

        return Jwts.builder()
                .setSubject(String.valueOf(user.getId())) // ← userId not email
                .claim("email", user.getEmail())          // ← email as claim
                .claim("name", user.getName())
                .claim("role", user.getRole())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 103600000))
                .signWith(jwtConfig.getSecretKey())
                .compact();

    }


    public Optional<Claims> parseToken(String token) {
        try {
            return Optional.of(getClaims(token));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }


    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(jwtConfig.getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}

