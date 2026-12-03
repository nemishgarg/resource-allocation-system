package com.resourceallocation.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateProjectRequest(

        @NotBlank
        String projectCode,

        @NotBlank
        String name,

        String description,

        @NotNull
        LocalDate startDate,

        LocalDate targetEndDate,

        @NotNull
        Long ownerId,

        @NotEmpty
        List<ProjectRequirementRequest> requirements

) {
}