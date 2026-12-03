package com.resourceallocation.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ProjectRequirementRequest(

        @NotNull
        Long skillId,

        @NotNull
        @Min(1)
        Integer requiredCapacityPercentage

) {
}