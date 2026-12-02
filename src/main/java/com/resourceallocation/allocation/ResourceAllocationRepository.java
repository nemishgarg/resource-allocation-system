package com.resourceallocation.allocation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface ResourceAllocationRepository extends JpaRepository<ResourceAllocation, Long>,
        JpaSpecificationExecutor<ResourceAllocation> {

    List<ResourceAllocation> findByEmployeeId(Long employeeId);

    List<ResourceAllocation> findByProjectId(Long projectId);
}