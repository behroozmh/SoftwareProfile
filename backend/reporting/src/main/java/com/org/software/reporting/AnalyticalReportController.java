package com.org.software.reporting;

import com.org.software.common.api.ApiResponse;
import com.org.software.reporting.ReportDtos.TechnologyCount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/reports")
@Tag(name = "Reporting", description = "Management dashboard and portfolio reports")
public class AnalyticalReportController {

    private final ReportingService reportingService;

    public AnalyticalReportController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/technology-distribution")
    @Operation(summary = "Get technology usage distribution across active software")
    public ApiResponse<List<TechnologyCount>> getTechnologyDistribution() {
        return ApiResponse.ok(reportingService.getTechnologyDistribution());
    }
}
