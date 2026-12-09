package com.resourceallocation.project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ProjectRepository extends JpaRepository<Project, Long>, JpaSpecificationExecutor<Project> {

    boolean existsByProjectCode(String projectCode);

    @Query(value = "SELECT nextval('project_code_seq')", nativeQuery = true)
    Long getNextProjectCodeSequence();
}