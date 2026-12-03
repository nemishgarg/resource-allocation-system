package com.resourceallocation.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UpdateEmployeeRequest(

        @NotBlank
        String firstName,

        @NotBlank
        String lastName,

        @NotNull
        Long designationId,

        Long managerId,

        @NotNull
        List<Long> skillIds

) {
}