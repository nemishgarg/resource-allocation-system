package com.resourceallocation.project.dto;

public record ProjectListResponse(

        Long id,

        String projectCode,

        String name,

        String ownerName,

        String status

) {
}