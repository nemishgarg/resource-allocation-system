package com.resourceallocation.security;

import com.resourceallocation.auth.dto.CurrentUserResponse;
import com.resourceallocation.employee.Employee;
import com.resourceallocation.employee.EmployeeRepository;
import com.resourceallocation.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final EmployeeRepository employeeRepository;

    public UserPrincipal getCurrentUser() {

        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        if (authentication == null) {
            throw new IllegalStateException("Authenticated user not found");
        }

        return (UserPrincipal) authentication.getPrincipal();
    }

    public Long getCurrentUserId() {

        return getCurrentUser().getUserId();
    }

    @Transactional(readOnly = true)
    public Employee getCurrentEmployee() {

        return employeeRepository.findByUserId(getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Current employee not found"));
    }

    public boolean hasRole(String role) {

        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority -> ("ROLE_" + role).equals(authority.getAuthority()));
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUserProfile() {
        Employee employee = getCurrentEmployee();

        return new CurrentUserResponse(employee.getId(), employee.getFirstName() + " " + employee.getLastName(),
                employee.getUser()
                .getEmail());
    }
}