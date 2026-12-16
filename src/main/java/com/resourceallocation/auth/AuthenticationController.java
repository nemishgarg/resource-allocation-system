package com.resourceallocation.auth;

import com.resourceallocation.auth.dto.AuthResponse;
import com.resourceallocation.auth.dto.AuthenticationResult;
import com.resourceallocation.auth.dto.CurrentUserResponse;
import com.resourceallocation.auth.dto.LoginRequest;
import com.resourceallocation.security.CurrentUserService;
import com.resourceallocation.security.config.JwtProperties;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    private final CurrentUserService currentUserService;

    private final JwtProperties jwtProperties;

    @Value("${app.cookie.secure}")
    private boolean secureCookie;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

        AuthenticationResult result = authenticationService.login(request);

        ResponseCookie refreshTokenCookie = ResponseCookie.from("refreshToken", result.refreshToken())
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/")
                .maxAge(jwtProperties.getRefreshTokenExpirationMs() / 1000)
                .build();

        AuthResponse response = AuthResponse.builder()
                .accessToken(result.accessToken())
                .expiresIn(result.expiresIn())
                .roles(result.roles())
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString())
                .body(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@CookieValue(name = "refreshToken") String refreshToken) {

        AuthResponse response = authenticationService.refreshToken(refreshToken);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@CookieValue("refreshToken") String refreshToken) {

        authenticationService.logout(refreshToken);

        ResponseCookie deleteCookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(secureCookie)
                .sameSite("Strict")
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .build();
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public CurrentUserResponse getCurrentUserProfile() {
        return currentUserService.getCurrentUserProfile();
    }
}