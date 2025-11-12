package com.hospital.auth.controller;

import com.hospital.auth.service.AuthService;
import com.hospital.common.dto.AuthRequest;
import com.hospital.common.dto.AuthResponse;
import com.hospital.common.enums.UserRole;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody AuthRequest request,
            @RequestParam(defaultValue = "PATIENT") UserRole role) {
        return ResponseEntity.ok(authService.register(request, role));
    }

    @PostMapping("/login/jwt")
    public ResponseEntity<AuthResponse> loginJwt(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.loginJwt(request));
    }

    @PostMapping("/login/basic")
    public ResponseEntity<AuthResponse> loginBasic(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.loginBasic(request));
    }

    @PostMapping("/login/session")
    public ResponseEntity<AuthResponse> loginSession(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.loginSession(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refreshToken(request.getRefreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        // Session-based logout is handled by Spring Security
        return ResponseEntity.ok().build();
    }

    // Inner class for refresh token request
    public static class RefreshTokenRequest {
        private String refreshToken;

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }
}

