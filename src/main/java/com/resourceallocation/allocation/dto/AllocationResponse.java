package com.resourceallocation.allocation.dto;

import com.resourceallocation.employee.dto.EmployeeSummaryResponse;
import com.resourceallocation.project.dto.ProjectSummaryResponse;
import com.resourceallocation.skill.dto.SkillResponse;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record AllocationResponse(

        Long id,

        EmployeeSummaryResponse employee,

        ProjectSummaryResponse project,

        SkillResponse skill,

        Integer allocationPercentage,

        LocalDate startDate,

        LocalDate endDate,

        boolean canEdit,

        boolean canDelete

) {
}