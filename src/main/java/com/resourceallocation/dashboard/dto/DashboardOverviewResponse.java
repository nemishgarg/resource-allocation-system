package com.resourceallocation.dashboard.dto;

public record DashboardOverviewResponse(

        Integer understaffedProjects,

        Integer overstaffedProjects,

        Integer availableEmployees,

        Integer fullyAllocatedEmployees,

        Integer totalAvailableCapacity

) {
}