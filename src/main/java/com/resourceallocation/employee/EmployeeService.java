package com.resourceallocation.employee;

import com.resourceallocation.allocation.ResourceAllocationRepository;
import com.resourceallocation.common.enums.EmploymentStatus;
import com.resourceallocation.designation.Designation;
import com.resourceallocation.designation.DesignationRepository;
import com.resourceallocation.employee.dto.CreateEmployeeRequest;
import com.resourceallocation.employee.dto.EmployeeResponse;
import com.resourceallocation.employee.dto.EmployeeSummaryResponse;
import com.resourceallocation.employee.dto.UpdateEmployeeRequest;
import com.resourceallocation.exception.BusinessValidationException;
import com.resourceallocation.exception.ResourceNotFoundException;
import com.resourceallocation.role.Role;
import com.resourceallocation.role.RoleRepository;
import com.resourceallocation.skill.Skill;
import com.resourceallocation.skill.SkillRepository;
import com.resourceallocation.user.User;
import com.resourceallocation.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private static final String DEFAULT_PASSWORD = "Welcome@123";

    private static final String EMPLOYEE_ROLE = "EMPLOYEE";

    private final EmployeeRepository employeeRepository;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final DesignationRepository designationRepository;

    private final SkillRepository skillRepository;

    private final ResourceAllocationRepository resourceAllocationRepository;

    private final PasswordEncoder passwordEncoder;

    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {

        if (userRepository.findByEmail(request.email())
                .isPresent()) {
            throw new BusinessValidationException("Email already exists");
        }

        Designation designation = designationRepository.findById(request.designationId())
                .orElseThrow(() -> new ResourceNotFoundException("Designation not found"));

        Employee manager = null;

        if (request.managerId() != null) {
            manager = employeeRepository.findById(request.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
        }

        Set<Skill> skills = loadSkills(request.skillIds());

        Role employeeRole = roleRepository.findByName(EMPLOYEE_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException("Employee role not found"));

        User user = new User();

        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setIsActive(true);
        user.setRoles(Set.of(employeeRole));

        user = userRepository.save(user);

        Employee employee = new Employee();

        employee.setEmployeeCode(generateEmployeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setUser(user);
        employee.setDesignation(designation);
        employee.setManager(manager);
        employee.setEmploymentStatus(EmploymentStatus.ACTIVE);
        employee.setJoinDate(request.joinDate());
        employee.setSkills(skills);

        employee = employeeRepository.save(employee);

        return EmployeeMapper.toResponse(employee);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        return EmployeeMapper.toResponse(employee);
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getEmployees(Pageable pageable) {

        return employeeRepository.findAll(pageable)
                .map(EmployeeMapper::toResponse);
    }

    public EmployeeResponse updateEmployee(Long employeeId, UpdateEmployeeRequest request) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Designation designation = designationRepository.findById(request.designationId())
                .orElseThrow(() -> new ResourceNotFoundException("Designation not found"));

        Employee manager = null;

        if (request.managerId() != null) {
            manager = employeeRepository.findById(request.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));
        }

        if (request.managerId() != null && request.managerId()
                .equals(employeeId)) {
            throw new BusinessValidationException("Employee cannot be assigned as their own manager");
        }

        Set<Skill> skills = loadSkills(request.skillIds());

        Set<Long> requestedSkillIds = skills.stream()
                .map(Skill::getId)
                .collect(Collectors.toSet());

        for (Skill existingSkill : employee.getSkills()) {
            if (!requestedSkillIds.contains(existingSkill.getId())) {
                validateSkillRemoval(employee, existingSkill);
            }
        }

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setDesignation(designation);
        employee.setManager(manager);
        employee.setSkills(skills);

        employee = employeeRepository.save(employee);

        return EmployeeMapper.toResponse(employee);
    }

    private Set<Skill> loadSkills(List<Long> skillIds) {

        List<Skill> skills = skillRepository.findAllById(skillIds);

        if (skills.size() != skillIds.size()) {
            throw new ResourceNotFoundException("One or more skills not found");
        }

        return Set.copyOf(skills);
    }

    private String generateEmployeeCode() {

        Long sequenceValue = employeeRepository.getNextEmployeeCodeSequence();

        return String.format("EMP%03d", sequenceValue);
    }

    @Transactional(readOnly = true)
    public List<EmployeeSummaryResponse> getEmployeeSummaries(boolean managerOrAdminOnly) {

        if (managerOrAdminOnly) {

            return employeeRepository.findEligibleProjectOwners(EmploymentStatus.ACTIVE, List.of("MANAGER", "ADMIN"))
                    .stream()
                    .map(EmployeeMapper::toSummaryResponse)
                    .toList();
        }

        return employeeRepository.findAll()
                .stream()
                .map(EmployeeMapper::toSummaryResponse)
                .toList();
    }

    private void validateSkillRemoval(Employee employee, Skill skill) {

        boolean hasOpenEndedAllocation =
                resourceAllocationRepository.existsByEmployeeIdAndSkillIdAndEndDateIsNull(employee.getId(),
                        skill.getId());
        boolean hasCurrentOrFutureAllocation =
                resourceAllocationRepository.existsByEmployeeIdAndSkillIdAndEndDateGreaterThanEqual(employee.getId(),
                        skill.getId(), LocalDate.now());

        if (hasOpenEndedAllocation || hasCurrentOrFutureAllocation) {
            throw new BusinessValidationException("Skill cannot be removed because active or future allocations " +
                    "exist" + " for this skill");
        }
    }
}