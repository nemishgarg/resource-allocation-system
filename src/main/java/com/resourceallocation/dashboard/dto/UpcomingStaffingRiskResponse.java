package com.resourceallocation.dashboard.dto;

import java.time.LocalDate;

public record UpcomingStaffingRiskResponse(

        Long projectId,

        String projectCode,

        String projectName,

        Long skillId,

        String skillName,

        LocalDate shortageDate,

        Integer gapCapacity

) {
}