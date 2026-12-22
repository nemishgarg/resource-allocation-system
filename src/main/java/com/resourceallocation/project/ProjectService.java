package com.resourceallocation.project;

import com.resourceallocation.allocation.ResourceAllocation;
import com.resourceallocation.allocation.ResourceAllocationRepository;
import com.resourceallocation.common.enums.EmploymentStatus;
import com.resourceallocation.common.enums.ProjectStatus;
import com.resourceallocation.employee.Employee;
import com.resourceallocation.employee.EmployeeRepository;
import com.resourceallocation.exception.BusinessValidationException;
import com.resourceallocation.exception.ResourceNotFoundException;
import com.resourceallocation.project.dto.*;
import com.resourceallocation.role.Role;
import com.resourceallocation.security.CurrentUserService;
import com.resourceallocation.skill.Skill;
import com.resourceallocation.skill.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private static final int MAX_SEARCH_LENGTH = 100;
    private static final int MAX_PAGE_SIZE = 100;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "projectCode", "projectName", "ownerName",
            "status", "targetEndDate");

    private final ProjectRepository projectRepository;

    private final ProjectRequirementRepository projectRequirementRepository;

    private final EmployeeRepository employeeRepository;

    private final SkillRepository skillRepository;

    private final ResourceAllocationRepository resourceAllocationRepository;

    private final CurrentUserService currentUserService;

    public ProjectDetailResponse createProject(CreateProjectRequest request) {

        validateProjectDates(request.startDate(), request.targetEndDate());
        validateDuplicateSkills(request.requirements());

        Employee owner = getProjectOwner(request.ownerId());
        Employee createdBy = currentUserService.getCurrentEmployee();

        Project project = new Project();

        project.setProjectCode(generateProjectCode());
        project.setName(request.name());
        project.setDescription(request.description());
        project.setStatus(ProjectStatus.PLANNED);
        project.setStartDate(request.startDate());
        project.setTargetEndDate(request.targetEndDate());
        project.setOwner(owner);
        project.setCreatedBy(createdBy);

        project = projectRepository.save(project);

        createProjectRequirements(project, request.requirements());

        project.setRequirements(projectRequirementRepository.findByProjectId(project.getId()));

        return ProjectMapper.toDetailResponse(project);
    }

    @Transactional(readOnly = true)
    public ProjectDetailResponse getProjectById(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        project.setRequirements(projectRequirementRepository.findByProjectId(project.getId()));

        return ProjectMapper.toDetailResponse(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectListResponse> getProjects(String search, Long ownerId, ProjectStatus status, Pageable pageable) {

        validateSearchLength(search);

        Pageable sortedPageable = buildProjectPageable(pageable);

        Specification<Project> specification = Specification.allOf(ProjectSpecifications.hasSearch(search),
                ProjectSpecifications.hasOwner(ownerId), ProjectSpecifications.hasStatus(status));

        return projectRepository.findAll(specification, sortedPageable)
                .map(ProjectMapper::toListResponse);
    }

    private Pageable buildProjectPageable(Pageable pageable) {

        if (pageable.isUnpaged()) {
            throw new BusinessValidationException("Project listing requires pagination");
        }

        if (pageable.getPageSize() > MAX_PAGE_SIZE) {
            throw new BusinessValidationException("Page size cannot exceed " + MAX_PAGE_SIZE);
        }

        Sort requestedSort = pageable.getSort();

        if (requestedSort.isUnsorted()) {
            requestedSort = Sort.by(Sort.Order.desc("id"));
        }

        List<Sort.Order> orders = new ArrayList<>();

        for (Sort.Order order : requestedSort) {

            String property = order.getProperty();

            if (!ALLOWED_SORT_FIELDS.contains(property)) {
                throw new BusinessValidationException("Unsupported project sort field: " + property);
            }

            switch (property) {
                case "projectName" -> orders.add(new Sort.Order(order.getDirection(), "name"));
                case "ownerName" -> {
                    orders.add(new Sort.Order(order.getDirection(), "owner.firstName"));
                    orders.add(new Sort.Order(order.getDirection(), "owner.lastName"));
                }
                default -> orders.add(order);
            }
        }

        boolean hasIdSort = orders.stream()
                .anyMatch(order -> "id".equals(order.getProperty()));

        if (!hasIdSort) {
            orders.add(Sort.Order.desc("id"));
        }

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(orders));
    }

    private void validateSearchLength(String search) {

        if (search != null && search.trim()
                .length() > MAX_SEARCH_LENGTH) {

            throw new BusinessValidationException("Search must not exceed " + MAX_SEARCH_LENGTH + " characters");
        }
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectSummaries(boolean allocationEligible) {

        List<Project> projects;

        if (!allocationEligible) {
            projects = projectRepository.findAllByOrderByNameAscIdAsc();
        } else {
            List<ProjectStatus> eligibleStatuses = List.of(ProjectStatus.PLANNED, ProjectStatus.ACTIVE);

            if (currentUserService.hasRole("ADMIN")) {
                projects = projectRepository.findByStatusInOrderByNameAscIdAsc(eligibleStatuses);
            } else if (currentUserService.hasRole("MANAGER")) {
                Long currentEmployeeId = currentUserService.getCurrentEmployee()
                        .getId();

                projects = projectRepository.findByOwnerIdAndStatusInOrderByNameAscIdAsc(currentEmployeeId,
                        eligibleStatuses);
            } else {
                throw new AccessDeniedException("You do not have permission to manage allocations");
            }
        }

        return projects.stream()
                .map(ProjectMapper::toSummaryResponse)
                .toList();
    }

    public ProjectDetailResponse updateProject(Long projectId, UpdateProjectRequest request) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        validateProjectOwnership(project);
        validateStatusRules(project, request);
        validateProjectDates(request.startDate(), request.targetEndDate());
        validateProjectDateChange(project, request.startDate(), request.targetEndDate());
        validateDuplicateSkills(request.requirements());

        Employee owner = getProjectOwner(request.ownerId());

        project.setName(request.name());
        project.setDescription(request.description());
        project.setOwner(owner);
        project.setTargetEndDate(request.targetEndDate());

        boolean wasPlanned = project.getStatus() == ProjectStatus.PLANNED;

        project.setStatus(request.status());

        if (wasPlanned) {
            project.setStartDate(request.startDate());
        }

        projectRepository.save(project);

        projectRequirementRepository.deleteAll(projectRequirementRepository.findByProjectId(projectId));
        projectRequirementRepository.flush();

        createProjectRequirements(project, request.requirements());

        project.setRequirements(projectRequirementRepository.findByProjectId(project.getId()));

        return ProjectMapper.toDetailResponse(project);
    }

    private Employee getProjectOwner(Long ownerId) {

        Employee owner = employeeRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Project owner not found"));

        if (owner.getEmploymentStatus() != EmploymentStatus.ACTIVE) {
            throw new BusinessValidationException("Only active employees can be assigned as project owners");
        }

        boolean eligibleOwner = owner.getUser()
                .getRoles()
                .stream()
                .map(Role::getName)
                .anyMatch(role -> "MANAGER".equals(role) || "ADMIN".equals(role));

        if (!eligibleOwner) {
            throw new BusinessValidationException("Project owner must have MANAGER or ADMIN role");
        }

        return owner;
    }

    private void createProjectRequirements(Project project, List<ProjectRequirementRequest> requirements) {

        for (ProjectRequirementRequest request : requirements) {

            Skill skill = skillRepository.findById(request.skillId())
                    .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));

            ProjectRequirement requirement = new ProjectRequirement();

            requirement.setProject(project);
            requirement.setSkill(skill);
            requirement.setRequiredCapacityPercentage(request.requiredCapacityPercentage());

            projectRequirementRepository.save(requirement);
        }
    }

    private void validateProjectDates(LocalDate startDate, LocalDate targetEndDate) {

        if (targetEndDate != null && targetEndDate.isBefore(startDate)) {
            throw new BusinessValidationException("Target end date cannot be before project start date");
        }
    }

    private void validateDuplicateSkills(List<ProjectRequirementRequest> requirements) {

        Set<Long> skillIds = new HashSet<>();

        for (ProjectRequirementRequest requirement : requirements) {
            if (!skillIds.add(requirement.skillId())) {
                throw new BusinessValidationException("Duplicate project skill requirements are not allowed");
            }
        }
    }

    private void validateStatusRules(Project project, UpdateProjectRequest request) {

        ProjectStatus currentStatus = project.getStatus();
        ProjectStatus requestedStatus = request.status();

        LocalDate today = LocalDate.now();

        if (currentStatus == ProjectStatus.COMPLETED || currentStatus == ProjectStatus.CANCELLED) {
            throw new BusinessValidationException("Completed or cancelled projects cannot be modified");
        }

        if (currentStatus == ProjectStatus.ACTIVE && !project.getStartDate()
                .equals(request.startDate())) {
            throw new BusinessValidationException("Project start date cannot be changed once the project is active");
        }

        if (currentStatus == ProjectStatus.PLANNED) {
            if (requestedStatus == ProjectStatus.COMPLETED) {
                throw new BusinessValidationException("A planned project cannot be completed directly. Activate it " +
                        "first");
            }

            if (requestedStatus == ProjectStatus.ACTIVE && request.startDate()
                    .isAfter(today)) {
                throw new BusinessValidationException("Project cannot be activated before its start date");
            }
        }

        if (currentStatus == ProjectStatus.ACTIVE && requestedStatus == ProjectStatus.PLANNED && project.getStartDate()
                .isBefore(today)) {
            throw new BusinessValidationException("An active project cannot be moved back to planned after its start " +
                    "date");
        }

        boolean movingToTerminal =
                requestedStatus == ProjectStatus.COMPLETED || requestedStatus == ProjectStatus.CANCELLED;

        if (movingToTerminal) {
            validateTerminalTransition(project);
        }
    }

    private void validateTerminalTransition(Project project) {

        boolean hasOutstandingAllocations =
                resourceAllocationRepository.existsByProjectIdAndEndDateIsNullOrProjectIdAndEndDateGreaterThanEqual(project.getId(), project.getId(), LocalDate.now());

        if (hasOutstandingAllocations) {
            throw new BusinessValidationException("Project cannot be completed or cancelled while current or future " + "allocations exist. End or remove those allocations first");
        }
    }

    private void validateProjectDateChange(Project project, LocalDate newStartDate, LocalDate newTargetEndDate) {

        List<ResourceAllocation> allocations = resourceAllocationRepository.findByProjectId(project.getId());

        for (ResourceAllocation allocation : allocations) {

            if (allocation.getStartDate()
                    .isBefore(newStartDate)) {
                throw new BusinessValidationException("Project dates cannot be updated because an existing " +
                        "allocation" + " starts before the proposed project start date");
            }

            if (newTargetEndDate != null) {
                if (allocation.getEndDate() == null) {
                    throw new BusinessValidationException("Project target end date cannot be set while open-ended " + "allocations exist. End those allocations first");
                }

                if (allocation.getEndDate()
                        .isAfter(newTargetEndDate)) {
                    throw new BusinessValidationException("Project target end date cannot be before an existing " +
                            "allocation end date");
                }
            }
        }
    }

    private String generateProjectCode() {

        Long sequence = projectRepository.getNextProjectCodeSequence();

        return String.format("PRJ%03d", sequence);
    }

    private void validateProjectOwnership(Project project) {

        if (currentUserService.hasRole("ADMIN")) {
            return;
        }

        Long currentEmployeeId = currentUserService.getCurrentEmployee()
                .getId();

        if (!project.getOwner()
                .getId()
                .equals(currentEmployeeId)) {
            throw new AccessDeniedException("You can only modify projects you own");
        }
    }
}