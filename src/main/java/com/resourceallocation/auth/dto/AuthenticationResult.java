package com.resourceallocation.auth.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record AuthenticationResult(

        String accessToken,

        String refreshToken,

        Long expiresIn,

        List<String> roles

) {
}