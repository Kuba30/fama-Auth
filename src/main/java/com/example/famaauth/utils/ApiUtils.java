package com.example.famaauth.utils;

import com.example.famaauth.security.JwtService;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ApiUtils {

    public static Cookie createAuthCookie(String value) {
        Cookie authorizationCookie = new Cookie(HttpHeaders.AUTHORIZATION, value);
        authorizationCookie.setHttpOnly(true);   // not accessible via JavaScript
        authorizationCookie.setSecure(true);      // only sent over HTTPS
        authorizationCookie.setPath("/");         // available for all paths
        authorizationCookie.setMaxAge(300);       // expires in 5 minutes
        return authorizationCookie;
    }

}