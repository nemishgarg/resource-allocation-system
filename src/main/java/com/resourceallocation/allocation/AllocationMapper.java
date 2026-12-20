package com.resourceallocation.allocation;

import com.resourceallocation.allocation.dto.AllocationResponse;
import com.resourceallocation.employee.EmployeeMapper;
import com.resourceallocation.project.ProjectMapper;
import com.resourceallocation.skill.dto.SkillResponse;

public final class AllocationMapper {

    private AllocationMapper() {
    }

    public static AllocationResponse toResponse(ResourceAllocation allocation, boolean canEdit, boolean canDelete) {

        return AllocationResponse.builder()
                .id(allocation.getId())
                .employee(EmployeeMapper.toSummaryResponse(allocation.getEmployee()))
                .project(ProjectMapper.toSummaryResponse(allocation.getProject()))
                .skill(new SkillResponse(allocation.getSkill()
                        .getId(), allocation.getSkill()
                        .getName()))
                .allocationPercentage(allocation.getAllocationPercentage())
                .startDate(allocation.getStartDate())
                .endDate(allocation.getEndDate())
                .canEdit(canEdit)
                .canDelete(canDelete)
                .build();
    }
}