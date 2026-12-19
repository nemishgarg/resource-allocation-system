package com.resourceallocation.allocation;

import com.resourceallocation.allocation.dto.AllocationStatusFilter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class AllocationSpecifications {

    private AllocationSpecifications() {
    }

    public static Specification<ResourceAllocation> hasEmployee(Long employeeId) {
        return (root, query, cb) ->
                employeeId == null
                        ? cb.conjunction()
                        : cb.equal(root.get("employee")
                        .get("id"), employeeId);
    }

    public static Specification<ResourceAllocation> hasProject(Long projectId) {
        return (root, query, cb) ->
                projectId == null
                        ? cb.conjunction()
                        : cb.equal(root.get("project")
                        .get("id"), projectId);
    }

    public static Specification<ResourceAllocation> hasSkill(Long skillId) {
        return (root, query, cb) ->
                skillId == null
                        ? cb.conjunction()
                        : cb.equal(root.get("skill")
                        .get("id"), skillId);
    }

    public static Specification<ResourceAllocation> hasStatus(
            AllocationStatusFilter status,
            LocalDate today) {

        return (root, query, cb) -> {

            if (status == null) {
                return cb.conjunction();
            }

            return switch (status) {
                case UPCOMING -> cb.greaterThan(root.get("startDate"), today);
                case ACTIVE -> cb.and(
                        cb.lessThanOrEqualTo(root.get("startDate"), today),
                        cb.or(
                                cb.isNull(root.get("endDate")),
                                cb.greaterThanOrEqualTo(root.get("endDate"), today)
                        )
                );
                case COMPLETED -> cb.lessThan(root.get("endDate"), today);
            };
        };
    }
}