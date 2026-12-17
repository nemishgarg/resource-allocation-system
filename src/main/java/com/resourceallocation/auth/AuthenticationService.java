package com.resourceallocation.auth;

import com.resourceallocation.auth.dto.AuthResponse;
import com.resourceallocation.auth.dto.AuthenticationResult;
import com.resourceallocation.auth.dto.LoginRequest;
import com.resourceallocation.exception.InvalidRefreshTokenException;
import com.resourceallocation.role.Role;
import com.resourceallocation.security.JwtService;
import com.resourceallocation.security.TokenHashService;
import com.resourceallocation.security.UserPrincipal;
import com.resourceallocation.security.UserPrincipalMapper;
import com.resourceallocation.security.config.JwtProperties;
import com.resourceallocation.user.User;
import com.resourceallocation.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;

    private final UserRepository userRepository;

    private final RefreshTokenRepository refreshTokenRepository;

    private final TokenHashService tokenHashService;

    private final JwtService jwtService;

    private final JwtProperties jwtProperties;

    public AuthenticationResult login(LoginRequest request) {

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(),
                request.password()));

        User user = userRepository.findByEmail(request.email())
                .orElseThrow();

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        UserPrincipal principal = UserPrincipalMapper.toPrincipal(user);
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);

        saveRefreshToken(user, refreshToken);

        return AuthenticationResult.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtProperties.getAccessTokenExpirationMs())
                .roles(roles)
                .build();
    }

    private void saveRefreshToken(User user, String refreshToken) {

        String refreshTokenHash = tokenHashService.sha256(refreshToken);

        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(refreshTokenHash);
        entity.setExpiresAt(LocalDateTime.now()
                .plus(Duration.ofMillis(jwtProperties.getRefreshTokenExpirationMs())));

        refreshTokenRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public AuthResponse refreshToken(String refreshToken) {

        if (jwtService.isTokenExpired(refreshToken)) {
            throw new InvalidRefreshTokenException("Invalid or expired refresh token");
        }

        String tokenHash = tokenHashService.sha256(refreshToken);

        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid or expired refresh token"));

        if (Boolean.TRUE.equals(storedToken.getIsRevoked()) || !storedToken.getExpiresAt()
                .isAfter(LocalDateTime.now())) {

            throw new InvalidRefreshTokenException("Invalid or expired refresh token");
        }

        User user = storedToken.getUser();

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new InvalidRefreshTokenException("Invalid or expired refresh token");
        }

        UserPrincipal principal = UserPrincipalMapper.toPrincipal(user);

        String accessToken = jwtService.generateAccessToken(principal);

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .toList();

        return AuthResponse.builder()
                .accessToken(accessToken)
                .expiresIn(jwtProperties.getAccessTokenExpirationMs())
                .roles(roles)
                .build();
    }

    public void logout(String refreshToken) {

        String tokenHash = tokenHashService.sha256(refreshToken);

        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        storedToken.setIsRevoked(true);

        refreshTokenRepository.save(storedToken);
    }
}