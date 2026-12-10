package com.resourceallocation.project;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectRequirementRepository extends JpaRepository<ProjectRequirement, Long> {

    List<ProjectRequirement> findByProjectId(Long projectId);

    Optional<ProjectRequirement> findByProjectIdAndSkillId(Long projectId, Long skillId);
}