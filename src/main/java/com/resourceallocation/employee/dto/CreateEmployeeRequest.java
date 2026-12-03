package com.resourceallocation.employee.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateEmployeeRequest(

        @NotBlank
        String employeeCode,

        @NotBlank
        String firstName,

        @NotBlank
        String lastName,

        @NotBlank
        @Email
        String email,

        @NotNull
        Long designationId,

        Long managerId,

        @NotNull
        LocalDate joinDate,

        @NotNull
        List<Long> skillIds

) {
}