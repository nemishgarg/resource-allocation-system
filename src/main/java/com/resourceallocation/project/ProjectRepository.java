package com.resourceallocation.project;

import com.resourceallocation.common.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;

public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    boolean existsByOwnerIdAndStatusIn(Long ownerId, Collection<ProjectStatus> statuses);

    @Query(value = "SELECT nextval('project_code_seq')", nativeQuery = true)
    Long getNextProjectCodeSequence();
}