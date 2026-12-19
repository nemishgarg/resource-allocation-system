package com.resourceallocation.allocation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, Long>,
        JpaSpecificationExecutor<ResourceAllocation> {

    List<ResourceAllocation> findByEmployeeId(Long employeeId);

    Page<ResourceAllocation> findByEmployeeId(Long employeeId, Pageable pageable);

    List<ResourceAllocation> findByProjectId(Long projectId);

    Page<ResourceAllocation> findByProjectId(Long projectId, Pageable pageable);

    List<ResourceAllocation> findByEmployeeIdAndIdNot(Long employeeId, Long allocationId);

    List<ResourceAllocation> findByProjectIdAndSkillId(Long projectId, Long skillId);

    List<ResourceAllocation> findByEmployeeIdAndProjectIdAndSkillId(Long employeeId, Long projectId, Long skillId);

    List<ResourceAllocation> findByEmployeeIdAndProjectIdAndSkillIdAndIdNot(Long employeeId, Long projectId,
                                                                            Long skillId, Long allocationId);

    boolean existsByEmployeeIdAndSkillIdAndEndDateIsNull(Long employeeId, Long skillId);

    boolean existsByEmployeeIdAndSkillIdAndEndDateGreaterThanEqual(Long employeeId, Long skillId, LocalDate date);

    boolean existsByEmployeeIdAndEndDateIsNullOrEmployeeIdAndEndDateGreaterThanEqual(Long employeeIdForOpenEnded,
                                                                                     Long employeeIdForFinite,
                                                                                     LocalDate date);

    boolean existsByProjectIdAndEndDateIsNullOrProjectIdAndEndDateGreaterThanEqual(Long projectIdForOpenEnded,
                                                                                   Long projectIdForFinite,
                                                                                   LocalDate date);
}