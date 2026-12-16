package com.resourceallocation.project.dto;

import com.resourceallocation.common.enums.ProjectStatus;
import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record ProjectDetailResponse(

        Long id,

        String projectCode,

        String name,

        String description,

        Long ownerId,

        String ownerName,

        ProjectStatus status,

        LocalDate startDate,

        LocalDate targetEndDate,

        List<ProjectRequirementResponse> requirements

) {
}