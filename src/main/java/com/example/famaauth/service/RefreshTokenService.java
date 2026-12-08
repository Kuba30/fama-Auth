package com.example.famaauth.service;

public interface RefreshTokenService {
    String generate(Long userId);
    Long validate(String token);
}
