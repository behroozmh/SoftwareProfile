package com.org.software.reporting;

import com.org.software.common.api.ApiResponse;
import com.org.software.reporting.ReportDtos.DashboardReport;
import com.org.software.reporting.ReportDtos.UnitCount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/reports")
@Tag(name = "Reporting", description = "Management dashboard and portfolio reports")
public class DashboardController {

    private final ReportingService reportingService;

    public DashboardController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get aggregated management dashboard metrics")
    public ApiResponse<DashboardReport> getDashboardData() {
        return ApiResponse.ok(reportingService.getDashboard());
    }

    @GetMapping("/software-by-unit")
    @Operation(summary = "Get software distribution by owner unit")
    public ApiResponse<List<UnitCount>> getSoftwareByUnit() {
        return ApiResponse.ok(reportingService.getSoftwareByUnit());
    }
}
