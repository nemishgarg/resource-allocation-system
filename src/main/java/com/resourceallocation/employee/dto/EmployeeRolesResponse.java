package com.resourceallocation.employee.dto;

import java.util.Set;

public record EmployeeRolesResponse(

        Long employeeId,

        Set<String> roles

) {
}