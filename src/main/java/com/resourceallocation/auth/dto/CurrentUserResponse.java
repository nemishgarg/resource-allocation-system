package com.resourceallocation.auth.dto;

public record CurrentUserResponse(

        Long employeeId,

        String fullName,

        String email

) {
}