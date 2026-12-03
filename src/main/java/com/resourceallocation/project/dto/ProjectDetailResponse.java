package com.resourceallocation.project.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectDetailResponse {

    private Long id;

    private String projectCode;

    private String name;

    private String description;

    private String ownerName;

    private String status;

    private LocalDate startDate;

    private LocalDate targetEndDate;

    private List<ProjectRequirementResponse> requirements;
}