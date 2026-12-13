package com.resourceallocation.allocation;

import com.resourceallocation.allocation.dto.AllocationResponse;
import com.resourceallocation.allocation.dto.CreateAllocationRequest;
import com.resourceallocation.allocation.dto.UpdateAllocationRequest;
import com.resourceallocation.common.enums.EmploymentStatus;
import com.resourceallocation.common.enums.ProjectStatus;
import com.resourceallocation.employee.Employee;
import com.resourceallocation.employee.EmployeeRepository;
import com.resourceallocation.exception.BusinessValidationException;
import com.resourceallocation.exception.ResourceNotFoundException;
import com.resourceallocation.project.Project;
import com.resourceallocation.project.ProjectRepository;
import com.resourceallocation.project.ProjectRequirementRepository;
import com.resourceallocation.security.CurrentUserService;
import com.resourceallocation.skill.Skill;
import com.resourceallocation.skill.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AllocationService {

    private final ResourceAllocationRepository allocationRepository;

    private final EmployeeRepository employeeRepository;

    private final ProjectRepository projectRepository;

    private final SkillRepository skillRepository;

    private final ProjectRequirementRepository projectRequirementRepository;

    private final CurrentUserService currentUserService;

    public AllocationResponse createAllocation(CreateAllocationRequest request) {

        Employee employee = getEmployee(request.employeeId());
        Project project = getProject(request.projectId());
        validateAllocationOwnership(project);
        Skill skill = getSkill(request.skillId());

        validateEmployee(employee);
        validateAllocationDates(request.startDate(), request.endDate());
        validateEmployeeSkill(employee, skill);
        validateProjectSkill(project, skill);
        validateProjectStatus(project);
        validateProjectBoundary(project, request.startDate(), request.endDate());
        validateOverlappingAllocation(employee.getId(), project.getId(), skill.getId(), request.startDate(),
                request.endDate(), null);
        validateEmployeeUtilization(employee.getId(), request.allocationPercentage(), request.startDate(),
                request.endDate(), null);

        ResourceAllocation allocation = new ResourceAllocation();

        allocation.setEmployee(employee);
        allocation.setProject(project);
        allocation.setSkill(skill);
        allocation.setAllocationPercentage(request.allocationPercentage());
        allocation.setStartDate(request.startDate());
        allocation.setEndDate(request.endDate());
        allocation.setAllocatedBy(currentUserService.getCurrentEmployee());

        allocation = allocationRepository.save(allocation);

        return AllocationMapper.toResponse(allocation);
    }

    public AllocationResponse updateAllocation(Long allocationId, UpdateAllocationRequest request) {

        ResourceAllocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));
        validateAllocationOwnership(allocation.getProject());

        Skill skill = getSkill(request.skillId());

        validateEmployee(allocation.getEmployee());
        validateAllocationDates(request.startDate(), request.endDate());
        validateEmployeeSkill(allocation.getEmployee(), skill);
        validateProjectSkill(allocation.getProject(), skill);
        validateProjectStatus(allocation.getProject());
        validateProjectBoundary(allocation.getProject(), request.startDate(), request.endDate());
        validateOverlappingAllocation(allocation.getEmployee()
                .getId(), allocation.getProject()
                .getId(), skill.getId(), request.startDate(), request.endDate(), allocationId);
        validateEmployeeUtilization(allocation.getEmployee()
                .getId(), request.allocationPercentage(), request.startDate(), request.endDate(), allocationId);

        allocation.setSkill(skill);
        allocation.setAllocationPercentage(request.allocationPercentage());
        allocation.setStartDate(request.startDate());
        allocation.setEndDate(request.endDate());

        allocation = allocationRepository.save(allocation);

        return AllocationMapper.toResponse(allocation);
    }

    @Transactional(readOnly = true)
    public AllocationResponse getAllocationById(Long allocationId) {

        ResourceAllocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));

        return AllocationMapper.toResponse(allocation);
    }

    @Transactional(readOnly = true)
    public Page<AllocationResponse> getAllocations(Pageable pageable) {

        return allocationRepository.findAll(pageable)
                .map(AllocationMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AllocationResponse> getMyAllocations(Pageable pageable) {

        Long employeeId = currentUserService.getCurrentEmployee()
                .getId();

        return allocationRepository.findByEmployeeId(employeeId, pageable)
                .map(AllocationMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AllocationResponse> getEmployeeAllocations(Long employeeId, Pageable pageable) {

        return allocationRepository.findByEmployeeId(employeeId, pageable)
                .map(AllocationMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AllocationResponse> getProjectAllocations(Long projectId, Pageable pageable) {

        return allocationRepository.findByProjectId(projectId, pageable)
                .map(AllocationMapper::toResponse);
    }

    public void deleteAllocation(Long allocationId) {

        ResourceAllocation allocation = allocationRepository.findById(allocationId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));
        validateAllocationOwnership(allocation.getProject());

        allocationRepository.delete(allocation);
    }

    private Employee getEmployee(Long employeeId) {

        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private Project getProject(Long projectId) {

        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private Skill getSkill(Long skillId) {

        return skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
    }

    private void validateEmployee(Employee employee) {

        if (employee.getEmploymentStatus() != EmploymentStatus.ACTIVE) {
            throw new BusinessValidationException("Inactive employees cannot be allocated");
        }
    }

    private void validateProjectStatus(Project project) {

        if (project.getStatus() == ProjectStatus.COMPLETED || project.getStatus() == ProjectStatus.CANCELLED) {
            throw new BusinessValidationException("Allocations cannot be created for completed or cancelled projects");
        }
    }

    private void validateAllocationDates(LocalDate startDate, LocalDate endDate) {

        if (endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessValidationException("Allocation end date cannot be before start date");
        }
    }

    private void validateEmployeeSkill(Employee employee, Skill skill) {

        boolean hasSkill = employee.getSkills()
                .stream()
                .map(Skill::getId)
                .anyMatch(skillId -> skillId.equals(skill.getId()));

        if (!hasSkill) {
            throw new BusinessValidationException("Employee does not possess the selected skill");
        }
    }

    private void validateProjectSkill(Project project, Skill skill) {

        projectRequirementRepository.findByProjectIdAndSkillId(project.getId(), skill.getId())
                .orElseThrow(() -> new BusinessValidationException("Selected skill is not part of project " +
                        "requirements"));
    }

    private void validateProjectBoundary(Project project, LocalDate startDate, LocalDate endDate) {

        if (startDate.isBefore(project.getStartDate())) {
            throw new BusinessValidationException("Allocation start date cannot be before project start date");
        }

        if (project.getTargetEndDate() != null && endDate != null && endDate.isAfter(project.getTargetEndDate())) {
            throw new BusinessValidationException("Allocation end date cannot be after project target end date");
        }
    }

    private void validateOverlappingAllocation(Long employeeId, Long projectId, Long skillId, LocalDate startDate,
                                               LocalDate endDate, Long allocationId) {

        List<ResourceAllocation> allocations;

        if (allocationId == null) {
            allocations = allocationRepository.findByEmployeeIdAndProjectIdAndSkillId(employeeId, projectId, skillId);
        } else {
            allocations = allocationRepository.findByEmployeeIdAndProjectIdAndSkillIdAndIdNot(employeeId, projectId,
                    skillId, allocationId);
        }

        for (ResourceAllocation allocation : allocations) {
            if (isOverlapping(startDate, endDate, allocation.getStartDate(), allocation.getEndDate())) {
                throw new BusinessValidationException("Overlapping allocation already exists for the same employee, " + "project and skill");
            }
        }
    }

    private void validateEmployeeUtilization(Long employeeId, Integer allocationPercentage, LocalDate startDate,
                                             LocalDate endDate, Long allocationId) {

        List<ResourceAllocation> allocations;

        if (allocationId == null) {
            allocations = allocationRepository.findByEmployeeId(employeeId);
        } else {
            allocations = allocationRepository.findByEmployeeIdAndIdNot(employeeId, allocationId);
        }

        int utilizedPercentage = allocationPercentage;

        for (ResourceAllocation allocation : allocations) {
            if (isOverlapping(startDate, endDate, allocation.getStartDate(), allocation.getEndDate())) {
                utilizedPercentage += allocation.getAllocationPercentage();
            }
        }

        if (utilizedPercentage > 100) {
            throw new BusinessValidationException("Employee utilization would exceed 100% during the selected " +
                    "allocation period");
        }
    }

    private boolean isOverlapping(LocalDate start1, LocalDate end1, LocalDate start2, LocalDate end2) {

        LocalDate effectiveEnd1 = end1 == null ? LocalDate.MAX : end1;
        LocalDate effectiveEnd2 = end2 == null ? LocalDate.MAX : end2;

        return !start1.isAfter(effectiveEnd2) && !start2.isAfter(effectiveEnd1);
    }

    private void validateAllocationOwnership(Project project) {

        if (currentUserService.hasRole("ADMIN")) {
            return;
        }

        Long currentEmployeeId = currentUserService.getCurrentEmployee()
                .getId();

        if (!project.getOwner()
                .getId()
                .equals(currentEmployeeId)) {
            throw new AccessDeniedException("You can only manage allocations for projects you own");
        }
    }
}