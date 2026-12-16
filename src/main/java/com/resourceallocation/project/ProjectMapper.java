package com.resourceallocation.project;

import com.resourceallocation.project.dto.ProjectDetailResponse;
import com.resourceallocation.project.dto.ProjectListResponse;
import com.resourceallocation.project.dto.ProjectRequirementResponse;
import com.resourceallocation.project.dto.ProjectSummaryResponse;

import java.util.List;

public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static ProjectDetailResponse toDetailResponse(Project project) {

        List<ProjectRequirementResponse> requirements = project.getRequirements()
                .stream()
                .map(ProjectMapper::toRequirementResponse)
                .toList();

        return ProjectDetailResponse.builder()
                .id(project.getId())
                .projectCode(project.getProjectCode())
                .name(project.getName())
                .description(project.getDescription())
                .ownerId(project.getOwner().getId())
                .ownerName(project.getOwner()
                        .getFirstName() + " " + project.getOwner()
                        .getLastName())
                .status(project.getStatus())
                .startDate(project.getStartDate())
                .targetEndDate(project.getTargetEndDate())
                .requirements(requirements)
                .build();
    }

    public static ProjectListResponse toListResponse(Project project) {

        return ProjectListResponse.builder()
                .id(project.getId())
                .projectCode(project.getProjectCode())
                .name(project.getName())
                .ownerId(project.getId())
                .ownerName(project.getOwner()
                        .getFirstName() + " " + project.getOwner()
                        .getLastName())
                .status(project.getStatus())
                .targetEndDate(project.getTargetEndDate())
                .build();
    }

    private static ProjectRequirementResponse toRequirementResponse(ProjectRequirement requirement) {

        return new ProjectRequirementResponse(requirement.getSkill()
                .getId(), requirement.getSkill()
                .getName(), requirement.getRequiredCapacityPercentage());
    }

    public static ProjectSummaryResponse toSummaryResponse(Project project) {

        return new ProjectSummaryResponse(project.getId(), project.getProjectCode(), project.getName());
    }
}