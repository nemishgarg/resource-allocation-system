package com.resourceallocation.employee.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record UpdateEmployeeRolesRequest(

        @NotEmpty
        Set<String> roles,

        @NotNull
        Boolean confirmSelfDemotion
) {
}