package com.resourceallocation.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record CreateProjectRequest(

        @NotBlank
        @Size(max = 255)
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