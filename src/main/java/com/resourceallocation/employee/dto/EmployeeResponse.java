package com.resourceallocation.employee.dto;

import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record EmployeeResponse(

        Long id,

        String employeeCode,

        String firstName,

        String lastName,

        String email,

        String designationName,

        String managerName,

        List<String> skills,

        String employmentStatus,

        LocalDate joinDate

) {
}