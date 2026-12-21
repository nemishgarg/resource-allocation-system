package com.resourceallocation.dashboard;

import com.resourceallocation.allocation.ResourceAllocation;
import com.resourceallocation.allocation.ResourceAllocationRepository;
import com.resourceallocation.common.enums.ProjectStatus;
import com.resourceallocation.common.enums.StaffingStatus;
import com.resourceallocation.dashboard.dto.*;
import com.resourceallocation.employee.Employee;
import com.resourceallocation.employee.EmployeeRepository;
import com.resourceallocation.exception.BusinessValidationException;
import com.resourceallocation.exception.ResourceNotFoundException;
import com.resourceallocation.project.Project;
import com.resourceallocation.project.ProjectRepository;
import com.resourceallocation.project.ProjectRequirement;
import com.resourceallocation.project.ProjectRequirementRepository;
import com.resourceallocation.skill.Skill;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final EmployeeRepository employeeRepository;

    private final ProjectRepository projectRepository;

    private final ProjectRequirementRepository projectRequirementRepository;

    private final ResourceAllocationRepository allocationRepository;

    private static final int PROJECT_RISK_HORIZON_DAYS = 365;

    /*
     * Internal calculation records
     */

    private record EmployeeCapacity(Employee employee, Integer utilizationPercentage, Integer availablePercentage) {
    }

    private record ProjectSkillCapacity(Project project, ProjectRequirement requirement, Integer requiredCapacity,
                                        Integer allocatedCapacity, Integer gapCapacity) {
    }

    private record ProjectCapacitySummary(Project project, Integer requiredCapacity, Integer allocatedCapacity,
                                          StaffingStatus staffingStatus) {
    }

    /*
     * Public APIs
     */

    public DashboardOverviewResponse getOverview(LocalDate evaluationDate) {

        List<EmployeeUtilizationResponse> utilizations = getUtilization(evaluationDate);
        List<ProjectStaffingStatusResponse> projectStatuses = getProjectStatus(evaluationDate);

        int understaffedProjects = (int) projectStatuses.stream()
                .filter(project -> project.staffingStatus() == StaffingStatus.UNDERSTAFFED)
                .count();

        int overstaffedProjects = (int) projectStatuses.stream()
                .filter(project -> project.staffingStatus() == StaffingStatus.OVERSTAFFED)
                .count();

        int availableEmployees = (int) utilizations.stream()
                .filter(employee -> employee.availablePercentage() > 0)
                .count();

        int fullyAllocatedEmployees = (int) utilizations.stream()
                .filter(employee -> employee.availablePercentage() == 0)
                .count();

        int totalAvailableCapacity = utilizations.stream()
                .mapToInt(EmployeeUtilizationResponse::availablePercentage)
                .sum();

        return new DashboardOverviewResponse(understaffedProjects, overstaffedProjects, availableEmployees,
                fullyAllocatedEmployees, totalAvailableCapacity);
    }

    public List<EmployeeUtilizationResponse> getUtilization(LocalDate evaluationDate) {

        return employeeRepository.findAll()
                .stream()
                .map(employee -> calculateEmployeeCapacity(employee, evaluationDate))
                .map(capacity -> new EmployeeUtilizationResponse(capacity.employee()
                        .getId(), capacity.employee()
                        .getEmployeeCode(), capacity.employee()
                        .getFirstName() + " " + capacity.employee()
                        .getLastName(), capacity.utilizationPercentage(), capacity.availablePercentage(),
                        capacity.employee()
                        .getSkills()
                        .stream()
                        .map(Skill::getName)
                        .toList()))
                .toList();
    }

    public List<StaffingGapResponse> getStaffingGaps(LocalDate evaluationDate, Long projectIdFilter,
                                                     boolean includeZeroGaps) {

        List<Project> projects;

        if (projectIdFilter == null) {
            projects = projectRepository.findAll();
        } else {
            projects = List.of(projectRepository.findById(projectIdFilter)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found")));
        }

        return projects.stream()
                .filter(project -> isProjectRelevantOnDate(project, evaluationDate))
                .flatMap(project -> projectRequirementRepository.findByProjectId(project.getId())
                        .stream())
                .map(requirement -> calculateProjectSkillCapacity(requirement, evaluationDate))
                .filter(capacity -> includeZeroGaps || capacity.gapCapacity() > 0)
                .map(capacity -> new StaffingGapResponse(capacity.project()
                        .getId(), capacity.project()
                        .getProjectCode(), capacity.project()
                        .getName(), capacity.requirement()
                        .getSkill()
                        .getId(), capacity.requirement()
                        .getSkill()
                        .getName(), capacity.requiredCapacity(), capacity.allocatedCapacity(), capacity.gapCapacity()))
                .toList();
    }

    public List<ProjectStaffingStatusResponse> getProjectStatus(LocalDate evaluationDate) {

        return projectRepository.findAll()
                .stream()
                .filter(project -> isProjectRelevantOnDate(project, evaluationDate))
                .map(project -> calculateProjectCapacitySummary(project, evaluationDate))
                .map(summary -> new ProjectStaffingStatusResponse(summary.project()
                        .getId(), summary.project()
                        .getProjectCode(), summary.project()
                        .getName(), summary.requiredCapacity(), summary.allocatedCapacity(), summary.staffingStatus()
                        , findNextStaffingRiskDate(summary.project())))
                .toList();
    }

    private List<UpcomingStaffingRiskResponse> calculateUpcomingRisksForProject(Project project, LocalDate today,
                                                                                LocalDate horizonDate) {
        if (project.getStatus() == ProjectStatus.COMPLETED || project.getStatus() == ProjectStatus.CANCELLED) {
            return List.of();
        }

        LocalDate baselineDate = project.getStartDate()
                .isAfter(today) ? project.getStartDate() : today;

        LocalDate effectiveHorizon = project.getTargetEndDate() == null ? horizonDate : project.getTargetEndDate()
                .isBefore(horizonDate) ? project.getTargetEndDate() : horizonDate;

        if (baselineDate.isAfter(effectiveHorizon)) {
            return List.of();
        }

        List<ProjectRequirement> requirements = projectRequirementRepository.findByProjectId(project.getId());
        List<ResourceAllocation> allocations = allocationRepository.findByProjectId(project.getId());

        List<UpcomingStaffingRiskResponse> risks = new ArrayList<>();

        for (ProjectRequirement requirement : requirements) {

            List<LocalDate> candidateDates = new ArrayList<>();
            candidateDates.add(baselineDate);

            for (ResourceAllocation allocation : allocations) {

                if (!allocation.getSkill()
                        .getId()
                        .equals(requirement.getSkill()
                                .getId())) {
                    continue;
                }

                LocalDate startDate = allocation.getStartDate();

                if (startDate.isAfter(baselineDate) && !startDate.isAfter(effectiveHorizon)) {
                    candidateDates.add(startDate);
                }

                LocalDate endDate = allocation.getEndDate();

                if (endDate != null && !endDate.equals(LocalDate.MAX)) {

                    LocalDate candidateDate = endDate.plusDays(1);

                    if (candidateDate.isAfter(baselineDate) && !candidateDate.isAfter(effectiveHorizon)) {
                        candidateDates.add(candidateDate);
                    }
                }
            }

            candidateDates = candidateDates.stream()
                    .distinct()
                    .sorted()
                    .toList();

            boolean wasUnderstaffed = false;

            for (LocalDate candidateDate : candidateDates) {

                ProjectSkillCapacity capacity = calculateProjectSkillCapacity(requirement, candidateDate);

                boolean isUnderstaffed = capacity.gapCapacity() > 0;

                if (candidateDate.isEqual(today) && !project.getStartDate()
                        .isAfter(today)) {
                    wasUnderstaffed = isUnderstaffed;
                    continue;
                }

                if (isUnderstaffed && !wasUnderstaffed) {

                    risks.add(new UpcomingStaffingRiskResponse(project.getId(), project.getProjectCode(),
                            project.getName(), requirement.getSkill()
                            .getId(), requirement.getSkill()
                            .getName(), candidateDate, capacity.gapCapacity()));

                    break;
                }

                wasUnderstaffed = isUnderstaffed;
            }
        }

        return risks;
    }

    public List<UpcomingStaffingRiskResponse> getUpcomingStaffingRisks(Integer horizonDays, Long projectIdFilter) {

        if (horizonDays == null || horizonDays < 1 || horizonDays > 365) {
            throw new BusinessValidationException("Horizon days must be between 1 and 365");
        }

        LocalDate today = LocalDate.now();
        LocalDate horizonDate = today.plusDays(horizonDays);

        List<Project> projects;

        if (projectIdFilter == null) {
            projects = projectRepository.findAll();
        } else {
            projects = List.of(projectRepository.findById(projectIdFilter)
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found")));
        }

        return projects.stream()
                .flatMap(project -> calculateUpcomingRisksForProject(project, today, horizonDate).stream())
                .sorted(Comparator.comparing(UpcomingStaffingRiskResponse::shortageDate))
                .toList();
    }

    /*
     * Employee Calculations
     */

    private EmployeeCapacity calculateEmployeeCapacity(Employee employee, LocalDate evaluationDate) {

        int utilizationPercentage = allocationRepository.findByEmployeeId(employee.getId())
                .stream()
                .filter(allocation -> isAllocationActiveOnDate(allocation, evaluationDate))
                .mapToInt(ResourceAllocation::getAllocationPercentage)
                .sum();

        int availablePercentage = Math.max(0, 100 - utilizationPercentage);

        return new EmployeeCapacity(employee, utilizationPercentage, availablePercentage);
    }

    /*
     * Project Calculations
     */

    private ProjectSkillCapacity calculateProjectSkillCapacity(ProjectRequirement requirement,
                                                               LocalDate evaluationDate) {

        int allocatedCapacity = allocationRepository.findByProjectIdAndSkillId(requirement.getProject()
                        .getId(), requirement.getSkill()
                        .getId())
                .stream()
                .filter(allocation -> isAllocationActiveOnDate(allocation, evaluationDate))
                .mapToInt(ResourceAllocation::getAllocationPercentage)
                .sum();

        int requiredCapacity = requirement.getRequiredCapacityPercentage();
        int gapCapacity = Math.max(0, requiredCapacity - allocatedCapacity);

        return new ProjectSkillCapacity(requirement.getProject(), requirement, requiredCapacity, allocatedCapacity,
                gapCapacity);
    }

    private ProjectCapacitySummary calculateProjectCapacitySummary(Project project, LocalDate evaluationDate) {

        List<ProjectRequirement> requirements = projectRequirementRepository.findByProjectId(project.getId());

        int requiredCapacity = 0;
        int allocatedCapacity = 0;

        for (ProjectRequirement requirement : requirements) {
            ProjectSkillCapacity skillCapacity = calculateProjectSkillCapacity(requirement, evaluationDate);
            requiredCapacity += skillCapacity.requiredCapacity();
            allocatedCapacity += skillCapacity.allocatedCapacity();
        }

        StaffingStatus staffingStatus;

        if (allocatedCapacity < requiredCapacity) {
            staffingStatus = StaffingStatus.UNDERSTAFFED;
        } else if (allocatedCapacity > requiredCapacity) {
            staffingStatus = StaffingStatus.OVERSTAFFED;
        } else {
            staffingStatus = StaffingStatus.FULLY_STAFFED;
        }

        return new ProjectCapacitySummary(project, requiredCapacity, allocatedCapacity, staffingStatus);
    }

    /*
     * Future Risk Calculations
     */

    private LocalDate findNextStaffingRiskDate(Project project) {

        LocalDate today = LocalDate.now();
        LocalDate horizonDate = project.getTargetEndDate() != null ? project.getTargetEndDate() :
                today.plusDays(PROJECT_RISK_HORIZON_DAYS);

        return calculateUpcomingRisksForProject(project, today, horizonDate).stream()
                .map(UpcomingStaffingRiskResponse::shortageDate)
                .min(LocalDate::compareTo)
                .orElse(null);
    }

    /*
     * Shared Helpers
     */

    private boolean isAllocationActiveOnDate(ResourceAllocation allocation, LocalDate evaluationDate) {

        boolean started = !allocation.getStartDate()
                .isAfter(evaluationDate);
        boolean notEnded = allocation.getEndDate() == null || !allocation.getEndDate()
                .isBefore(evaluationDate);

        return started && notEnded;
    }

    private boolean isProjectRelevantOnDate(Project project, LocalDate evaluationDate) {

        if (project.getStatus() == ProjectStatus.CANCELLED || project.getStatus() == ProjectStatus.COMPLETED) {
            return false;
        }

        boolean started = !project.getStartDate()
                .isAfter(evaluationDate);
        boolean notEnded = project.getTargetEndDate() == null || !project.getTargetEndDate()
                .isBefore(evaluationDate);

        return started && notEnded;
    }
}