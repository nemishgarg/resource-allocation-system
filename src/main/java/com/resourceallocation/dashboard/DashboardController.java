package com.resourceallocation.dashboard;

import com.resourceallocation.dashboard.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public DashboardOverviewResponse getOverview(@RequestParam(required = false) @DateTimeFormat(iso =
            DateTimeFormat.ISO.DATE) LocalDate evaluationDate) {

        return dashboardService.getOverview(getEvaluationDate(evaluationDate));
    }

    @GetMapping("/utilization")
    public List<EmployeeUtilizationResponse> getUtilization(@RequestParam(required = false) @DateTimeFormat(iso =
            DateTimeFormat.ISO.DATE) LocalDate evaluationDate) {

        return dashboardService.getUtilization(getEvaluationDate(evaluationDate));
    }

    @GetMapping("/staffing-gaps")
    public List<StaffingGapResponse> getStaffingGaps(@RequestParam(required = false) @DateTimeFormat(iso =
            DateTimeFormat.ISO.DATE) LocalDate evaluationDate, @RequestParam(required = false) Long projectId,
                                                     @RequestParam(defaultValue = "false") boolean includeZeroGaps) {

        return dashboardService.getStaffingGaps(getEvaluationDate(evaluationDate), projectId, includeZeroGaps);
    }

    @GetMapping("/project-status")
    public List<ProjectStaffingStatusResponse> getProjectStatus(@RequestParam(required = false) @DateTimeFormat(iso =
            DateTimeFormat.ISO.DATE) LocalDate evaluationDate) {

        return dashboardService.getProjectStatus(getEvaluationDate(evaluationDate));
    }

    @GetMapping("/upcoming-risks")
    public List<UpcomingStaffingRiskResponse> getUpcomingStaffingRisks(@RequestParam(defaultValue = "90") Integer horizonDays, @RequestParam(required = false) Long projectId) {

        return dashboardService.getUpcomingStaffingRisks(horizonDays, projectId);
    }

    private LocalDate getEvaluationDate(LocalDate evaluationDate) {
        return evaluationDate != null ? evaluationDate : LocalDate.now();
    }
}