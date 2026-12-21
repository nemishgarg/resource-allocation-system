package com.resourceallocation.employee;

import com.resourceallocation.common.enums.EmploymentStatus;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class EmployeeSpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private EmployeeSpecifications() {
    }

    public static Specification<Employee> hasSearch(String search) {

        return (root, query, cb) -> {

            if (search == null || search.isBlank()) {
                return cb.conjunction();
            }

            String pattern = toLikePattern(search);

            Expression<String> firstName = cb.lower(root.get("firstName"));
            Expression<String> lastName = cb.lower(root.get("lastName"));
            Expression<String> fullName = cb.lower(
                    cb.concat(
                            cb.concat(root.get("firstName"), " "),
                            root.get("lastName")
                    )
            );
            Expression<String> employeeCode = cb.lower(root.get("employeeCode"));

            return cb.or(
                    cb.like(firstName, pattern, LIKE_ESCAPE),
                    cb.like(lastName, pattern, LIKE_ESCAPE),
                    cb.like(fullName, pattern, LIKE_ESCAPE),
                    cb.like(employeeCode, pattern, LIKE_ESCAPE)
            );
        };
    }

    public static Specification<Employee> hasEmail(String email) {

        return (root, query, cb) -> {

            if (email == null || email.isBlank()) {
                return cb.conjunction();
            }

            String pattern = toLikePattern(email);

            return cb.like(
                    cb.lower(
                            root.join("user", JoinType.INNER)
                                    .get("email")
                    ),
                    pattern,
                    LIKE_ESCAPE
            );
        };
    }

    public static Specification<Employee> hasDesignation(Long designationId) {

        return (root, query, cb) -> {

            if (designationId == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("designation")
                            .get("id"),
                    designationId
            );
        };
    }

    public static Specification<Employee> hasEmploymentStatus(
            EmploymentStatus employmentStatus) {

        return (root, query, cb) -> {

            if (employmentStatus == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("employmentStatus"),
                    employmentStatus
            );
        };
    }

    public static Specification<Employee> hasManager(Long managerId) {

        return (root, query, cb) -> {

            if (managerId == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("manager")
                            .get("id"),
                    managerId
            );
        };
    }

    private static String toLikePattern(String value) {

        String normalized = value.trim()
                .toLowerCase(Locale.ROOT);

        return "%" + escapeLike(normalized) + "%";
    }

    private static String escapeLike(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}