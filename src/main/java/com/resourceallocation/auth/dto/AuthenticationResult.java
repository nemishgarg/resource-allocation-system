package com.resourceallocation.auth.dto;

import lombok.Builder;

@Builder
public record AuthenticationResult(

        String accessToken,

        String refreshToken,

        Long expiresIn

) {
}