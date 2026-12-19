package com.resourceallocation.allocation;

import com.resourceallocation.allocation.dto.AllocationResponse;
import com.resourceallocation.allocation.dto.AllocationStatusFilter;
import com.resourceallocation.allocation.dto.CreateAllocationRequest;
import com.resourceallocation.allocation.dto.UpdateAllocationRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/allocations")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationService allocationService;

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AllocationResponse createAllocation(@Valid @RequestBody CreateAllocationRequest request) {

        return allocationService.createAllocation(request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/{allocationId}")
    public AllocationResponse getAllocationById(@PathVariable Long allocationId) {

        return allocationService.getAllocationById(allocationId);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping
    public Page<AllocationResponse> getAllocations(@RequestParam(required = false) Long employeeId,
                                                   @RequestParam(required = false) Long projectId,
                                                   @RequestParam(required = false) Long skillId,
                                                   @RequestParam(required = false) AllocationStatusFilter status,
                                                   Pageable pageable) {

        return allocationService.getAllocations(employeeId, projectId, skillId, status, pageable);
    }

    @GetMapping("/me")
    public Page<AllocationResponse> getMyAllocations(Pageable pageable) {

        return allocationService.getMyAllocations(pageable);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/employee/{employeeId}")
    public Page<AllocationResponse> getEmployeeAllocations(@PathVariable Long employeeId, Pageable pageable) {

        return allocationService.getEmployeeAllocations(employeeId, pageable);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @GetMapping("/project/{projectId}")
    public Page<AllocationResponse> getProjectAllocations(@PathVariable Long projectId, Pageable pageable) {

        return allocationService.getProjectAllocations(projectId, pageable);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @PutMapping("/{allocationId}")
    public AllocationResponse updateAllocation(@PathVariable Long allocationId,
                                               @Valid @RequestBody UpdateAllocationRequest request) {

        return allocationService.updateAllocation(allocationId, request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @DeleteMapping("/{allocationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAllocation(@PathVariable Long allocationId) {

        allocationService.deleteAllocation(allocationId);
    }
}