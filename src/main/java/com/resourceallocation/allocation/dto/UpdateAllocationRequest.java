package com.resourceallocation.allocation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UpdateAllocationRequest(

        @NotNull
        Long skillId,

        @NotNull
        @Min(1)
        @Max(100)
        Integer allocationPercentage,

        @NotNull
        LocalDate startDate,

        LocalDate endDate

) {
}