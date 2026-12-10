package com.resourceallocation.allocation;

import com.resourceallocation.allocation.dto.AllocationResponse;
import com.resourceallocation.allocation.dto.CreateAllocationRequest;
import com.resourceallocation.allocation.dto.UpdateAllocationRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/allocations")
@RequiredArgsConstructor
public class AllocationController {

    private final AllocationService allocationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AllocationResponse createAllocation(@Valid @RequestBody CreateAllocationRequest request) {

        return allocationService.createAllocation(request);
    }

    @GetMapping("/{allocationId}")
    public AllocationResponse getAllocationById(@PathVariable Long allocationId) {

        return allocationService.getAllocationById(allocationId);
    }

    @GetMapping
    public Page<AllocationResponse> getAllocations(Pageable pageable) {

        return allocationService.getAllocations(pageable);
    }

    @GetMapping("/employee/{employeeId}")
    public Page<AllocationResponse> getEmployeeAllocations(@PathVariable Long employeeId, Pageable pageable) {

        return allocationService.getEmployeeAllocations(employeeId, pageable);
    }

    @GetMapping("/project/{projectId}")
    public Page<AllocationResponse> getProjectAllocations(@PathVariable Long projectId, Pageable pageable) {

        return allocationService.getProjectAllocations(projectId, pageable);
    }

    @PutMapping("/{allocationId}")
    public AllocationResponse updateAllocation(@PathVariable Long allocationId, @Valid @RequestBody UpdateAllocationRequest request) {

        return allocationService.updateAllocation(allocationId, request);
    }

    @DeleteMapping("/{allocationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAllocation(@PathVariable Long allocationId) {

        allocationService.deleteAllocation(allocationId);
    }
}