package com.resourceallocation.project.dto;

import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record ProjectDetailResponse(

        Long id,

        String projectCode,

        String name,

        String description,

        String ownerName,

        String status,

        LocalDate startDate,

        LocalDate targetEndDate,

        List<ProjectRequirementResponse> requirements

) {
}