package com.resourceallocation.project.dto;

public record ProjectRequirementResponse(

        Long skillId,

        String skillName,

        Integer requiredCapacityPercentage

) {
}