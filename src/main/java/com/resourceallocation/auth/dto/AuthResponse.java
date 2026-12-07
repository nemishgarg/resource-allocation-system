package com.resourceallocation.auth.dto;

import lombok.Builder;

@Builder
public record AuthResponse(

        String accessToken,

        Long expiresIn

) {
}