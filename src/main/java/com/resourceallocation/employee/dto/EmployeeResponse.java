package com.resourceallocation.employee.dto;

import com.resourceallocation.common.enums.EmploymentStatus;
import com.resourceallocation.designation.dto.DesignationResponse;
import com.resourceallocation.skill.dto.SkillResponse;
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

        DesignationResponse designation,

        EmployeeSummaryResponse manager,

        List<SkillResponse> skills,

        EmploymentStatus employmentStatus,

        LocalDate joinDate

) {
}