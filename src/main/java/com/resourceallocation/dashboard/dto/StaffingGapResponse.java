package com.resourceallocation.dashboard.dto;

public record StaffingGapResponse(

        Long projectId,

        String projectCode,

        String projectName,

        Long skillId,

        String skillName,

        Integer requiredCapacity,

        Integer allocatedCapacity,

        Integer gapCapacity

) {
}