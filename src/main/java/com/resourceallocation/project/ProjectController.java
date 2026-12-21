package com.resourceallocation.project;

import com.resourceallocation.common.enums.ProjectStatus;
import com.resourceallocation.project.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectDetailResponse createProject(@Valid @RequestBody CreateProjectRequest request) {

        return projectService.createProject(request);
    }

    @GetMapping("/{projectId}")
    public ProjectDetailResponse getProjectById(@PathVariable Long projectId) {

        return projectService.getProjectById(projectId);
    }

    @GetMapping
    public Page<ProjectListResponse> getProjects(@RequestParam(required = false) String search,
                                                 @RequestParam(required = false) Long ownerId,
                                                 @RequestParam(required = false) ProjectStatus status,
                                                 Pageable pageable) {

        return projectService.getProjects(search, ownerId, status, pageable);
    }

    @GetMapping("/summary")
    public List<ProjectSummaryResponse> getProjectSummaries(@RequestParam(defaultValue = "false") boolean allocationEligible) {

        return projectService.getProjectSummaries(allocationEligible);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PutMapping("/{projectId}")
    public ProjectDetailResponse updateProject(@PathVariable Long projectId,
                                               @Valid @RequestBody UpdateProjectRequest request) {

        return projectService.updateProject(projectId, request);
    }
}