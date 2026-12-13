package com.resourceallocation.employee;

import com.resourceallocation.employee.dto.CreateEmployeeRequest;
import com.resourceallocation.employee.dto.EmployeeResponse;
import com.resourceallocation.employee.dto.EmployeeSummaryResponse;
import com.resourceallocation.employee.dto.UpdateEmployeeRequest;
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
    public Page<EmployeeResponse> getEmployees(Pageable pageable) {

        return employeeService.getEmployees(pageable);
    }

    @GetMapping("/summary")
    public List<EmployeeSummaryResponse> getEmployeeSummaries(@RequestParam(defaultValue = "false") boolean managerOrAdminOnly) {

        return employeeService.getEmployeeSummaries(managerOrAdminOnly);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{employeeId}")
    public EmployeeResponse updateEmployee(@PathVariable Long employeeId,
                                           @Valid @RequestBody UpdateEmployeeRequest request) {

        return employeeService.updateEmployee(employeeId, request);
    }
}