package com.org.software.reporting;

import com.org.software.common.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/reports")
@Tag(name = "Reporting", description = "داشبورد و گزارش‌های مدیریتی")
public class RiskTechnicalDebtReportController {

    @GetMapping("/high-risks")
    @Operation(summary = "فهرست ریسک‌های با شدت بالا")
    public ApiResponse<List<Map<String, Object>>> getHighRisks() {
        return ApiResponse.ok(List.of());
    }

    @GetMapping("/technical-debts")
    @Operation(summary = "خلاصه بدهی‌های فنی")
    public ApiResponse<Map<String, Object>> getTechnicalDebts() {
        return ApiResponse.ok(Map.of(
                "totalItems", 0,
                "totalEstimatedHours", 0,
                "items", List.of()
        ));
    }
}
