package com.example.famaauth.controller;

import com.example.famaauth.model.dto.response.UserDTO;
import com.example.famaauth.model.dto.request.LoginRequest;
import com.example.famaauth.model.dto.request.RegisterRequest;
import com.example.famaauth.model.dto.response.IamResponse;
import com.example.famaauth.service.AuthService;
import com.example.famaauth.utils.ApiUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Register, login and token management")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(
            summary = "Register a new user",
            description = "Creates a new user and returns authentication details"
    )
    public ResponseEntity<IamResponse<UserDTO>> register(
            @RequestBody @Valid RegisterRequest request,
            HttpServletResponse response) {
        log.trace("POST /auth/register email={}", request.getEmail());

        IamResponse<UserDTO> result = authService.registerUser(request);
        Cookie authorizationCookie = ApiUtils.createAuthCookie(result.getPayload().getToken());
        response.addCookie(authorizationCookie);

        return ResponseEntity.ok(result);
    }

    @PostMapping("/login")
    @Operation(
            summary = "Log in user",
            description = "Logs in user and returns authentication details"
    )
    public ResponseEntity<IamResponse<UserDTO>> login(
            @RequestBody @Valid LoginRequest request,
            HttpServletResponse response) {
        log.trace("POST /auth/login email={}", request.getEmail());

        IamResponse<UserDTO> result = authService.login(request);
        Cookie authorizationCookie = ApiUtils.createAuthCookie(result.getPayload().getToken());
        response.addCookie(authorizationCookie);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/refreshToken")
    @Operation(
            summary = "Refresh token",
            description = "Refreshes access token and returns new authentication details"
    )
    public ResponseEntity<IamResponse<UserDTO>> refreshToken(
            @RequestParam(name = "token") String refreshToken,
            HttpServletResponse response) {
        log.trace("GET /auth/refreshToken");

        IamResponse<UserDTO> result = authService.refreshAccessToken(refreshToken);
        Cookie authorizationCookie = ApiUtils.createAuthCookie(result.getPayload().getToken());
        response.addCookie(authorizationCookie);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/getProfile")
    @Operation(
            summary = "Get current user profile",
            description = "Returns profile of the currently authenticated user"
    )
    public ResponseEntity<IamResponse<UserDTO>> getProfile() {
        log.trace("GET /auth/getProfile");

        IamResponse<UserDTO> result = authService.getProfile();
        return ResponseEntity.ok(result);
    }
}