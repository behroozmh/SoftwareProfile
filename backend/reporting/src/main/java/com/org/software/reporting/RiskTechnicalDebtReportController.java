package com.org.software.reporting;

import com.org.software.common.api.ApiResponse;
import com.org.software.reporting.ReportDtos.HighRiskItem;
import com.org.software.reporting.ReportDtos.TechnicalDebtReport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/reports")
@Tag(name = "Reporting", description = "Management dashboard and portfolio reports")
public class RiskTechnicalDebtReportController {

    private final ReportingService reportingService;

    public RiskTechnicalDebtReportController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/high-risks")
    @Operation(summary = "Get open high risks above the score threshold")
    public ApiResponse<List<HighRiskItem>> getHighRisks(
            @RequestParam(defaultValue = "0.7") double minScore) {
        return ApiResponse.ok(reportingService.getHighRisks(minScore));
    }

    @GetMapping("/technical-debts")
    @Operation(summary = "Get technical debt summary and items")
    public ApiResponse<TechnicalDebtReport> getTechnicalDebts() {
        return ApiResponse.ok(reportingService.getTechnicalDebts());
    }
}
