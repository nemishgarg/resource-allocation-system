package com.resourceallocation.dashboard.dto;

import java.util.List;

public record EmployeeUtilizationResponse(

        Long employeeId,

        String employeeCode,

        String employeeName,

        Integer utilizationPercentage,

        Integer availablePercentage,

        List<String> skills

) {
}