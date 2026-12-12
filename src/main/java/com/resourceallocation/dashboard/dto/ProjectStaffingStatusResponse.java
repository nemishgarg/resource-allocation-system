package com.resourceallocation.dashboard.dto;

import com.resourceallocation.common.enums.StaffingStatus;

import java.time.LocalDate;

public record ProjectStaffingStatusResponse(

        Long projectId,

        String projectCode,

        String projectName,

        Integer requiredCapacity,

        Integer allocatedCapacity,

        StaffingStatus staffingStatus,

        LocalDate nextStaffingRiskDate

) {
}