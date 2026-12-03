package com.resourceallocation.allocation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AllocationResponse {

    private Long id;

    private String employeeName;

    private String employeeCode;

    private String projectName;

    private String skillName;

    private Integer allocationPercentage;

    private LocalDate startDate;

    private LocalDate endDate;
}