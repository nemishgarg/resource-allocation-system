package com.resourceallocation.project;

import com.resourceallocation.common.enums.ProjectStatus;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public final class ProjectSpecifications {

    private static final char LIKE_ESCAPE = '\\';

    private ProjectSpecifications() {
    }

    public static Specification<Project> hasSearch(String search) {

        return (root, query, cb) -> {

            if (search == null || search.isBlank()) {
                return cb.conjunction();
            }

            String pattern = toLikePattern(search);

            Expression<String> projectName = cb.lower(root.get("name"));
            Expression<String> projectCode = cb.lower(root.get("projectCode"));

            return cb.or(
                    cb.like(projectName, pattern, LIKE_ESCAPE),
                    cb.like(projectCode, pattern, LIKE_ESCAPE)
            );
        };
    }

    public static Specification<Project> hasOwner(Long ownerId) {

        return (root, query, cb) -> {

            if (ownerId == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("owner")
                            .get("id"),
                    ownerId
            );
        };
    }

    public static Specification<Project> hasStatus(ProjectStatus status) {

        return (root, query, cb) -> {

            if (status == null) {
                return cb.conjunction();
            }

            return cb.equal(
                    root.get("status"),
                    status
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