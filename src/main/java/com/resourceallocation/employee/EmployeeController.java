package com.resourceallocation.employee;

import com.resourceallocation.common.enums.EmploymentStatus;
import com.resourceallocation.employee.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse createEmployee(@Valid @RequestBody CreateEmployeeRequest request) {

        return employeeService.createEmployee(request);
    }

    @GetMapping("/{employeeId}")
    public EmployeeResponse getEmployeeById(@PathVariable Long employeeId) {

        return employeeService.getEmployeeById(employeeId);
    }

    @GetMapping
    public Page<EmployeeResponse> getEmployees(@RequestParam(required = false) String search, @RequestParam(required
            = false) String email, @RequestParam(required = false) Long designationId,
                                               @RequestParam(required = false) EmploymentStatus employmentStatus,
                                               @RequestParam(required = false) Long managerId, Pageable pageable) {

        return employeeService.getEmployees(search, email, designationId, employmentStatus, managerId, pageable);
    }

    @GetMapping("/summary")
    public List<EmployeeSummaryResponse> getEmployeeSummaries(@RequestParam(defaultValue = "false") boolean managerOrAdminOnly, @RequestParam(defaultValue = "false") boolean includeInactive) {

        return employeeService.getEmployeeSummaries(managerOrAdminOnly, includeInactive);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{employeeId}")
    public EmployeeResponse updateEmployee(@PathVariable Long employeeId,
                                           @Valid @RequestBody UpdateEmployeeRequest request) {

        return employeeService.updateEmployee(employeeId, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{employeeId}/roles")
    public EmployeeRolesResponse updateEmployeeRoles(@PathVariable Long employeeId,
                                                     @Valid @RequestBody UpdateEmployeeRolesRequest request) {

        return employeeService.updateEmployeeRoles(employeeId, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{employeeId}/roles")
    public EmployeeRolesResponse getEmployeeRoles(@PathVariable Long employeeId) {

        return employeeService.getEmployeeRoles(employeeId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{employeeId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateEmployee(@PathVariable Long employeeId) {

        employeeService.deactivateEmployee(employeeId);
    }
}