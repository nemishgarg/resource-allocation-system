package com.resourceallocation.employee;

import com.resourceallocation.designation.dto.DesignationResponse;
import com.resourceallocation.employee.dto.EmployeeResponse;
import com.resourceallocation.employee.dto.EmployeeSummaryResponse;
import com.resourceallocation.skill.dto.SkillResponse;

import java.util.List;

public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static EmployeeResponse toResponse(Employee employee) {

        EmployeeSummaryResponse manager = null;

        if (employee.getManager() != null) {
            manager = toSummaryResponse(employee.getManager());
        }

        DesignationResponse designation = new DesignationResponse(
                employee.getDesignation()
                        .getId(),
                employee.getDesignation()
                        .getName()
        );

        List<SkillResponse> skills = employee.getSkills()
                .stream()
                .map(skill -> new SkillResponse(
                        skill.getId(),
                        skill.getName()
                ))
                .toList();

        return EmployeeResponse.builder()
                .id(employee.getId())
                .employeeCode(employee.getEmployeeCode())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getUser()
                        .getEmail())
                .designation(designation)
                .manager(manager)
                .skills(skills)
                .employmentStatus(employee.getEmploymentStatus())
                .joinDate(employee.getJoinDate())
                .build();
    }

    public static EmployeeSummaryResponse toSummaryResponse(Employee employee) {
        return new EmployeeSummaryResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName() + " " + employee.getLastName()
        );
    }
}