package com.example.famaauth.config;

import com.example.famaauth.model.entity.User;
import com.example.famaauth.repository.UserRepository;
import com.example.famaauth.security.JwtFilter;
import com.example.famaauth.security.JwtService;
import com.example.famaauth.service.impl.AuthServiceImpl;
import com.example.famaauth.service.impl.RefreshTokenServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.time.Instant;
import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

//    private final CorsConfigurationSource corsConfigurationSource;
    private final JwtFilter jwtFilter;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AppConfig appConfig;
    private final RefreshTokenServiceImpl refreshTokenService;// ← add for refresh token

    private static final String[] PUBLIC_POST_ENDPOINTS = {
            "/auth/login",
            "/auth/register"
    };

    private static final String[] PUBLIC_GET_ENDPOINTS = {
            "/auth/refreshToken",
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/webjars/**",
            "/images/**"
    };

    private static final String[] PUBLIC_OPTION_ENDPOINTS = {"/**"};

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(cors -> cors.configurationSource(request -> {
                    CorsConfiguration config = new CorsConfiguration();
                    config.setAllowedOrigins(List.of(
                            "http://localhost:8080",  // gateway Swagger
                            "http://localhost:3000",
                            "http://localhost:5173"
                    ));
                    config.setAllowedMethods(List.of("*"));
                    config.setAllowedHeaders(List.of("*"));
                    config.setAllowCredentials(true);
                    return config;
                }))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(c -> c
                        .requestMatchers(HttpMethod.POST, PUBLIC_POST_ENDPOINTS).permitAll()
                        .requestMatchers(HttpMethod.GET, PUBLIC_GET_ENDPOINTS).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, PUBLIC_OPTION_ENDPOINTS).permitAll()
                        .requestMatchers("/oauth2/**", "/login/oauth2/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                        .anyRequest().authenticated()
                )
                .sessionManagement(c ->
                        c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(
                                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request, response, ex) ->
                                response.setStatus(HttpStatus.FORBIDDEN.value()))
                )
                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo
                                .userService(appConfig.oauth2UserService()))
                        .successHandler((request, response, authentication) -> {
                            OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
                            String email = oAuth2User.getAttribute("email");

                            // find user — guaranteed to exist because
                            // oauth2UserService() already created them above
                            User user = userRepository.findByEmail(email)
                                    .orElseThrow(() -> new RuntimeException(
                                            "User not found after OAuth2: " + email));

                            // generate both tokens same as normal login
                            String jwt = jwtService.generateAccessToken(user);
                            String refreshToken = refreshTokenService.generate(user.getId());

                            response.setContentType("application/json");
                            response.getWriter().write("""
                                    {
                                      "message": "success",
                                      "success": true,
                                      "payload": {
                                        "token": "%s",
                                        "refreshToken": "%s",
                                        "email": "%s",
                                        "name": "%s"
                                      }
                                    }
                                    """.formatted(
                                    jwt, refreshToken,
                                    user.getEmail(), user.getName()));
                        })
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }


}