package com.resourceallocation.allocation.dto;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record AllocationResponse(

        Long id,

        String employeeName,

        String employeeCode,

        String projectName,

        String skillName,

        Integer allocationPercentage,

        LocalDate startDate,

        LocalDate endDate

) {
}