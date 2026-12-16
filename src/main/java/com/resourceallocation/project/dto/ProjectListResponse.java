package com.resourceallocation.project.dto;

import com.resourceallocation.common.enums.ProjectStatus;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record ProjectListResponse(

        Long id,

        String projectCode,

        String name,

        Long ownerId,

        String ownerName,

        ProjectStatus status,

        LocalDate targetEndDate

) {
}