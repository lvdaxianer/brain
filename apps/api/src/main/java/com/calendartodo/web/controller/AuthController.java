package com.calendartodo.web.controller;

import com.calendartodo.application.service.AuthService;
import com.calendartodo.domain.entity.User;
import com.calendartodo.infrastructure.security.JwtUtil;
import com.calendartodo.web.dto.AuthResponse;
import com.calendartodo.web.dto.LoginRequest;
import com.calendartodo.web.dto.RegisterRequest;
import com.calendartodo.web.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * 认证控制器
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * 刷新 Token
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestHeader("Authorization") String bearerToken) {
        String refreshToken = bearerToken.substring(7);
        return ResponseEntity.ok(authService.refreshToken(refreshToken));
    }

    /**
     * 获取当前用户
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @RequestHeader("Authorization") String bearerToken) {
        String accessToken = bearerToken.substring(7);
        UUID userId = jwtUtil.getUserIdFromToken(accessToken);
        User user = authService.getCurrentUser(userId);

        return ResponseEntity.ok(UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .build());
    }

    /**
     * 更新头像
     */
    @PutMapping("/avatar")
    public ResponseEntity<UserResponse> updateAvatar(
            @RequestHeader("Authorization") String bearerToken,
            @RequestParam String avatarUrl) {
        String accessToken = bearerToken.substring(7);
        UUID userId = jwtUtil.getUserIdFromToken(accessToken);
        User user = authService.updateAvatar(userId, avatarUrl);

        return ResponseEntity.ok(UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .build());
    }
}