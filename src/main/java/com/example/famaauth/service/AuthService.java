package com.example.famaauth.service;

import com.example.famaauth.model.dto.response.UserDTO;
import com.example.famaauth.model.dto.request.LoginRequest;
import com.example.famaauth.model.dto.request.RegisterRequest;
import com.example.famaauth.model.dto.response.IamResponse;

public interface AuthService {
    IamResponse<UserDTO> registerUser(RegisterRequest request);
    IamResponse<UserDTO> login(LoginRequest request);
    IamResponse<UserDTO> refreshAccessToken(String refreshToken);
    IamResponse<UserDTO> getProfile();
}
