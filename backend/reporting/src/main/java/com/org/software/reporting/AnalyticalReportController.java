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
public class AnalyticalReportController {

    @GetMapping("/technology-distribution")
    @Operation(summary = "توزیع فناوری‌های مورد استفاده در سبد نرم‌افزار")
    public ApiResponse<List<Map<String, Object>>> getTechnologyDistribution() {
        return ApiResponse.ok(List.of());
    }
}
