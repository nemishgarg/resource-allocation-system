package com.resourceallocation.auth;

import com.resourceallocation.auth.dto.AuthenticationResult;
import com.resourceallocation.auth.dto.LoginRequest;
import com.resourceallocation.exception.BusinessValidationException;
import com.resourceallocation.security.JwtService;
import com.resourceallocation.security.UserPrincipal;
import com.resourceallocation.security.UserPrincipalMapper;
import com.resourceallocation.security.config.JwtProperties;
import com.resourceallocation.user.User;
import com.resourceallocation.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;

    private final RefreshTokenRepository refreshTokenRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final JwtProperties jwtProperties;

    public AuthenticationResult login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessValidationException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {

            throw new BusinessValidationException("Invalid email or password");
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {

            throw new BusinessValidationException("User account is disabled");
        }

        UserPrincipal principal = UserPrincipalMapper.toPrincipal(user);

        String accessToken = jwtService.generateAccessToken(principal);

        String refreshToken = jwtService.generateRefreshToken(principal);

        String refreshTokenHash = passwordEncoder.encode(refreshToken);

        RefreshToken refreshTokenEntity = new RefreshToken();

        refreshTokenEntity.setUser(user);

        refreshTokenEntity.setTokenHash(refreshTokenHash);

        refreshTokenEntity.setExpiresAt(LocalDateTime.now()
                .plus(Duration.ofMillis(jwtProperties.getRefreshTokenExpirationMs())));

        refreshTokenRepository.save(refreshTokenEntity);

        return AuthenticationResult.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtProperties.getAccessTokenExpirationMs())
                .build();
    }
}