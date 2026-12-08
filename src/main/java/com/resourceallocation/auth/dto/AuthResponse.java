package com.resourceallocation.auth.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record AuthResponse(

        String accessToken,

        Long expiresIn,

        List<String> roles

) {
}