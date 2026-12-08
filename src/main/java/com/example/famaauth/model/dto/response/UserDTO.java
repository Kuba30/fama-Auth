package com.example.famaauth.model.dto.response;

import lombok.Data;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO implements Serializable {

    private Long id;
    private String name;
    private String email;
    private String role;
    private String address;
    private Instant createdAt;
    private String token;         // JWT access token
    private String refreshToken;  // refresh token
}
