package com.resourceallocation.project.dto;

import com.resourceallocation.common.enums.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record UpdateProjectRequest(

        @NotBlank
        String name,

        String description,

        @NotNull
        Long ownerId,

        @NotNull
        LocalDate startDate,

        LocalDate targetEndDate,

        @NotNull
        ProjectStatus status,

        @NotEmpty
        List<ProjectRequirementRequest> requirements

) {
}