package com.resourceallocation.allocation;

import com.resourceallocation.allocation.dto.AllocationResponse;

public final class AllocationMapper {

    private AllocationMapper() {
    }

    public static AllocationResponse toResponse(ResourceAllocation allocation) {

        return AllocationResponse.builder()
                .id(allocation.getId())
                .employeeName(allocation.getEmployee()
                        .getFirstName() + " " + allocation.getEmployee()
                        .getLastName())
                .employeeCode(allocation.getEmployee()
                        .getEmployeeCode())
                .projectName(allocation.getProject()
                        .getName())
                .skillName(allocation.getSkill()
                        .getName())
                .allocationPercentage(allocation.getAllocationPercentage())
                .startDate(allocation.getStartDate())
                .endDate(allocation.getEndDate())
                .build();
    }
}