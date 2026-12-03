package com.resourceallocation.exception;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ApiErrorResponse(

        LocalDateTime timestamp,

        Integer status,

        String error,

        String message

) {
}