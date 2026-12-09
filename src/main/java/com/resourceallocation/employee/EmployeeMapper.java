package com.resourceallocation.employee;

import com.resourceallocation.employee.dto.EmployeeResponse;
import com.resourceallocation.employee.dto.EmployeeSummaryResponse;
import com.resourceallocation.skill.Skill;

import java.util.List;

public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static EmployeeResponse toResponse(Employee employee) {

        String managerName = null;

        if (employee.getManager() != null) {
            managerName = employee.getManager()
                    .getFirstName() + " " + employee.getManager()
                    .getLastName();
        }

        List<String> skills = employee.getSkills()
                .stream()
                .map(Skill::getName)
                .toList();

        return EmployeeResponse.builder()
                .id(employee.getId())
                .employeeCode(employee.getEmployeeCode())
                .firstName(employee.getFirstName())
                .lastName(employee.getLastName())
                .email(employee.getUser()
                        .getEmail())
                .designationName(employee.getDesignation()
                        .getName())
                .managerName(managerName)
                .skills(skills)
                .employmentStatus(employee.getEmploymentStatus())
                .joinDate(employee.getJoinDate())
                .build();
    }

    public static EmployeeSummaryResponse toSummaryResponse(Employee employee) {

        return new EmployeeSummaryResponse(employee.getId(), employee.getEmployeeCode(),
                employee.getFirstName() + " " + employee.getLastName());
    }
}