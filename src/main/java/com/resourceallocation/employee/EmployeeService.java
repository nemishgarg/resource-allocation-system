package com.resourceallocation.employee;

import com.resourceallocation.allocation.ResourceAllocationRepository;
import com.resourceallocation.auth.RefreshTokenRepository;
import com.resourceallocation.common.enums.EmploymentStatus;
import com.resourceallocation.common.enums.ProjectStatus;
import com.resourceallocation.designation.Designation;
import com.resourceallocation.designation.DesignationRepository;
import com.resourceallocation.employee.dto.*;
import com.resourceallocation.exception.BusinessValidationException;
import com.resourceallocation.exception.ResourceNotFoundException;
import com.resourceallocation.project.ProjectRepository;
import com.resourceallocation.role.Role;
import com.resourceallocation.role.RoleRepository;
import com.resourceallocation.security.CurrentUserService;
import com.resourceallocation.skill.Skill;
import com.resourceallocation.skill.SkillRepository;
import com.resourceallocation.user.User;
import com.resourceallocation.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {

    private static final String DEFAULT_PASSWORD = "Welcome@123";
    private static final String EMPLOYEE_ROLE = "EMPLOYEE";
    private static final String MANAGER_ROLE = "MANAGER";
    private static final String ADMIN_ROLE = "ADMIN";

    private static final Set<String> ALLOWED_ROLES = Set.of(EMPLOYEE_ROLE, MANAGER_ROLE, ADMIN_ROLE);

    private static final Set<ProjectStatus> OPEN_PROJECT_STATUSES = Set.of(ProjectStatus.PLANNED, ProjectStatus.ACTIVE);

    private static final int MAX_SEARCH_LENGTH = 100;
    private static final int MAX_PAGE_SIZE = 100;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "employeeCode", "employeeName", "email",
            "designationName", "managerName", "employmentStatus", "joinDate");

    private final EmployeeRepository employeeRepository;

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final DesignationRepository designationRepository;

    private final SkillRepository skillRepository;

    private final ResourceAllocationRepository resourceAllocationRepository;

    private final ProjectRepository projectRepository;

    private final RefreshTokenRepository refreshTokenRepository;

    private final CurrentUserService currentUserService;

    private final PasswordEncoder passwordEncoder;

    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {

        if (userRepository.findByEmail(request.email())
                .isPresent()) {
            throw new BusinessValidationException("Email already exists");
        }

        Designation designation = designationRepository.findById(request.designationId())
                .orElseThrow(() -> new ResourceNotFoundException("Designation not found"));

        Employee manager = getEligibleReportingManager(request.managerId());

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
    public Page<EmployeeResponse> getEmployees(String search, String email, Long designationId,
                                               EmploymentStatus employmentStatus, Long managerId, Pageable pageable) {

        validateSearchLength(search, "Search");
        validateSearchLength(email, "Email");

        Specification<Employee> specification = Specification.allOf(EmployeeSpecifications.hasSearch(search),
                EmployeeSpecifications.hasEmail(email), EmployeeSpecifications.hasDesignation(designationId),
                EmployeeSpecifications.hasEmploymentStatus(employmentStatus),
                EmployeeSpecifications.hasManager(managerId));

        Pageable sortedPageable = buildEmployeePageable(pageable);

        return employeeRepository.findAll(specification, sortedPageable)
                .map(EmployeeMapper::toResponse);
    }

    private void validateSearchLength(String value, String fieldName) {

        if (value != null && value.trim()
                .length() > MAX_SEARCH_LENGTH) {
            throw new BusinessValidationException(fieldName + " must not exceed " + MAX_SEARCH_LENGTH + " characters");
        }
    }

    private Pageable buildEmployeePageable(Pageable pageable) {

        if (pageable.isUnpaged()) {
            throw new BusinessValidationException("Employee listing requires pagination");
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
                throw new BusinessValidationException("Unsupported employee sort field: " + property);
            }

            switch (property) {
                case "employeeName" -> {
                    orders.add(new Sort.Order(order.getDirection(), "firstName"));
                    orders.add(new Sort.Order(order.getDirection(), "lastName"));
                }
                case "email" -> orders.add(new Sort.Order(order.getDirection(), "user.email"));
                case "designationName" -> orders.add(new Sort.Order(order.getDirection(), "designation.name"));
                case "managerName" -> {
                    orders.add(new Sort.Order(order.getDirection(), "manager.firstName"));
                    orders.add(new Sort.Order(order.getDirection(), "manager.lastName"));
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

    public EmployeeResponse updateEmployee(Long employeeId, UpdateEmployeeRequest request) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        Designation designation = designationRepository.findById(request.designationId())
                .orElseThrow(() -> new ResourceNotFoundException("Designation not found"));

        if (request.managerId() != null && request.managerId()
                .equals(employeeId)) {

            throw new BusinessValidationException("Employee cannot be assigned as their own manager");
        }

        Employee manager = getEligibleReportingManager(request.managerId());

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

    @Transactional(readOnly = true)
    public List<EmployeeSummaryResponse> getEmployeeSummaries(boolean managerOrAdminOnly, boolean includeInactive) {

        List<Employee> employees;

        if (managerOrAdminOnly) {
            employees = employeeRepository.findEligibleProjectOwners(EmploymentStatus.ACTIVE, List.of(MANAGER_ROLE,
                    ADMIN_ROLE));
        } else if (includeInactive) {
            employees = employeeRepository.findAllByOrderByFirstNameAscLastNameAscIdAsc();
        } else {
            employees =
                    employeeRepository.findByEmploymentStatusOrderByFirstNameAscLastNameAscIdAsc(EmploymentStatus.ACTIVE);
        }

        return employees.stream()
                .map(EmployeeMapper::toSummaryResponse)
                .toList();
    }

    public EmployeeRolesResponse updateEmployeeRoles(Long employeeId, UpdateEmployeeRolesRequest request) {

        // Shared lock: serialize all ADMIN membership changes.
        roleRepository.findByNameForUpdate(ADMIN_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException("ADMIN role not found"));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        User user = userRepository.findByIdWithRoles(employee.getUser()
                        .getId())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        Set<String> requestedRoles = request.roles();

        if (!requestedRoles.contains(EMPLOYEE_ROLE)) {
            throw new BusinessValidationException("EMPLOYEE role is mandatory");
        }

        if (!ALLOWED_ROLES.containsAll(requestedRoles)) {
            throw new BusinessValidationException("One or more requested roles are invalid");
        }

        Set<String> existingRoles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        boolean removingAdmin = existingRoles.contains(ADMIN_ROLE) && !requestedRoles.contains(ADMIN_ROLE);

        boolean removingManagementEligibility =
                (existingRoles.contains(MANAGER_ROLE) || existingRoles.contains(ADMIN_ROLE)) && !requestedRoles.contains(MANAGER_ROLE) && !requestedRoles.contains(ADMIN_ROLE);

        if (employee.getEmploymentStatus() != EmploymentStatus.ACTIVE && (requestedRoles.contains(MANAGER_ROLE) || requestedRoles.contains(ADMIN_ROLE))) {

            throw new BusinessValidationException("Inactive employees cannot receive elevated roles");
        }

        if (removingAdmin) {

            if (userRepository.countActiveAdmins() <= 1) {
                throw new BusinessValidationException("Cannot remove ADMIN access. At least one active administrator "
                        + "must remain");
            }

            boolean selfDemotion = user.getId()
                    .equals(currentUserService.getCurrentUserId());

            if (selfDemotion && !Boolean.TRUE.equals(request.confirmSelfDemotion())) {

                throw new BusinessValidationException("Explicit confirmation is required to remove your own ADMIN " + "access");
            }
        }

        if (removingManagementEligibility && projectRepository.existsByOwnerIdAndStatusIn(employeeId,
                OPEN_PROJECT_STATUSES)) {

            throw new BusinessValidationException("Employee owns planned or active projects. Transfer project " +
                    "ownership before removing management " + "roles");
        }

        Set<Role> roles = new HashSet<>();

        for (String roleName : requestedRoles) {

            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

            roles.add(role);
        }

        user.setRoles(roles);
        userRepository.save(user);

        return new EmployeeRolesResponse(employeeId, Set.copyOf(requestedRoles));
    }

    private Employee getEligibleReportingManager(Long managerId) {

        if (managerId == null) {
            return null;
        }

        Employee manager = employeeRepository.findById(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manager not found"));

        if (manager.getEmploymentStatus() != EmploymentStatus.ACTIVE) {
            throw new BusinessValidationException("Only active employees can be reporting managers");
        }

        return manager;
    }

    private Set<Skill> loadSkills(List<Long> skillIds) {

        if (skillIds == null) {
            throw new BusinessValidationException("Skill IDs must be provided");
        }

        Set<Long> uniqueSkillIds = new HashSet<>(skillIds);

        if (uniqueSkillIds.size() != skillIds.size()) {
            throw new BusinessValidationException("Duplicate employee skills are not allowed");
        }

        List<Skill> skills = skillRepository.findAllById(uniqueSkillIds);

        if (skills.size() != uniqueSkillIds.size()) {
            throw new ResourceNotFoundException("One or more skills not found");
        }

        return Set.copyOf(skills);
    }

    private String generateEmployeeCode() {

        Long sequenceValue = employeeRepository.getNextEmployeeCodeSequence();

        return String.format("EMP%03d", sequenceValue);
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

    @Transactional(readOnly = true)
    public EmployeeRolesResponse getEmployeeRoles(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        User user = userRepository.findByIdWithRoles(employee.getUser()
                        .getId())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        Set<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        return new EmployeeRolesResponse(employeeId, roles);
    }

    public void deactivateEmployee(Long employeeId) {

        // Shared lock protects against concurrent ADMIN demotion/deactivation.
        roleRepository.findByNameForUpdate(ADMIN_ROLE)
                .orElseThrow(() -> new ResourceNotFoundException("ADMIN role not found"));

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (employee.getEmploymentStatus() == EmploymentStatus.INACTIVE) {
            throw new BusinessValidationException("Employee is already inactive");
        }

        User user = userRepository.findByIdWithRoles(employee.getUser()
                        .getId())
                .orElseThrow(() -> new ResourceNotFoundException("User account not found"));

        boolean isAdmin = user.getRoles()
                .stream()
                .map(Role::getName)
                .anyMatch(ADMIN_ROLE::equals);

        if (isAdmin && Boolean.TRUE.equals(user.getIsActive()) && userRepository.countActiveAdmins() <= 1) {

            throw new BusinessValidationException("Cannot deactivate the last active administrator");
        }

        if (projectRepository.existsByOwnerIdAndStatusIn(employeeId, OPEN_PROJECT_STATUSES)) {

            throw new BusinessValidationException("Employee owns planned or active projects. Transfer project " +
                    "ownership before deactivation");
        }

        boolean hasCurrentOrFutureAllocations =
                resourceAllocationRepository.existsByEmployeeIdAndEndDateIsNullOrEmployeeIdAndEndDateGreaterThanEqual(employeeId, employeeId, LocalDate.now());

        if (hasCurrentOrFutureAllocations) {
            throw new BusinessValidationException("Employee has active or future allocations. End or remove these " + "allocations before deactivation");
        }

        employee.setEmploymentStatus(EmploymentStatus.INACTIVE);
        user.setIsActive(false);

        employeeRepository.save(employee);
        userRepository.save(user);

        refreshTokenRepository.revokeAllByUserId(user.getId());
    }
}