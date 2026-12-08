package com.example.famaauth.service.impl;

import com.example.famaauth.kafka.NotificationProducer;
import com.example.famaauth.mapper.UserMapper;
import com.example.famaauth.model.dto.request.LoginRequest;
import com.example.famaauth.model.dto.request.RegisterRequest;
import com.example.famaauth.model.dto.response.UserDTO;
import com.example.famaauth.model.dto.response.IamResponse;
import com.example.famaauth.model.entity.RefreshToken;
import com.example.famaauth.model.entity.User;
import com.example.famaauth.redis.RateLimit;
import com.example.famaauth.repository.RefreshTokenRepository;
import com.example.famaauth.repository.UserRepository;
import com.example.famaauth.security.JwtService;
import com.example.famaauth.service.AuthService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService, UserDetailsService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final NotificationProducer  notificationProducer;
    private final RefreshTokenServiceImpl refreshTokenServiceImpl;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    @RateLimit(maxAttempts = 3, durationMinutes = 60, keyPrefix = "rate:register")
    @Override
    @Transactional
    public IamResponse<UserDTO> registerUser(@NotNull RegisterRequest request) {
        log.debug("Registering user email={}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered: " + request.getEmail());
        }

        User newUser = new User();
        newUser.setName(request.getName());
        newUser.setEmail(request.getEmail());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setRole("USER");
        newUser.setAddress(request.getAddress());
        newUser.setCreatedAt(Instant.now());
        userRepository.save(newUser);

        notificationProducer.publishUserRegistered(
                newUser.getId(),
                newUser.getName(),
                newUser.getEmail()
        );

        log.debug("User saved id={}", newUser.getId());


        String accessToken = jwtService.generateAccessToken(newUser);
        String refreshToken = refreshTokenServiceImpl.generate(newUser.getId());

        return IamResponse.success(
                userMapper.toDTO(newUser, accessToken, refreshToken));
    }

    @RateLimit(maxAttempts = 5, durationMinutes = 1, keyPrefix = "rate:login")
    @Override
    @Transactional
    public IamResponse<UserDTO> login(@NotNull LoginRequest request) {
        log.debug("Login attempt email={}", request.getEmail());

        // find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // manually verify password - no AuthenticationManager needed
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        String refreshToken = refreshTokenServiceImpl.generate(user.getId());

        String accessToken = jwtService.generateAccessToken(user);

        log.debug("Login successful userId={}", user.getId());

        return IamResponse.success(
                userMapper.toDTO(user, accessToken, refreshToken));
    }

    @Override
    public IamResponse<UserDTO> refreshAccessToken(String token) {
        Long userId = refreshTokenServiceImpl.validate(token); // ← validates from Redis

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String newAccessToken = jwtService.generateAccessToken(user);

        return IamResponse.success(
                userMapper.toDTO(user, newAccessToken, token));
    }

    @Override
    @Transactional(readOnly = true)
    public IamResponse<UserDTO> getProfile() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        log.debug("Getting profile email={}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return IamResponse.success(userMapper.toDTO(user));
    }

    public RefreshToken generateOrUpdateRefreshToken(User user) {
        refreshTokenRepository.deleteByUserId(user.getId());

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString().replace("-", ""));
        refreshToken.setUserId(user.getId());
        refreshToken.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        refreshToken.setCreated(Instant.now());

        return refreshTokenRepository.save(refreshToken);
    }

}