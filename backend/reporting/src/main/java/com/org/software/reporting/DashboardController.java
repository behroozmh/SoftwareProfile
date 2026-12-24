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
public class DashboardController {

    @GetMapping("/dashboard")
    @Operation(summary = "خلاصه آماری داشبورد مدیریتی")
    public ApiResponse<Map<String, Object>> getDashboardData() {
        return ApiResponse.ok(Map.of(
                "totalSoftware", 0,
                "operationalSoftware", 0,
                "inProgressSoftware", 0,
                "retiredOrStoppedSoftware", 0,
                "proposedSoftware", 0,
                "checklistTemplateCount", 0,
                "lifecycleDistribution", List.of(),
                "importanceDistribution", List.of()
        ));
    }

    @GetMapping("/software-by-unit")
    @Operation(summary = "شمارش نرم‌افزارها به تفکیک واحد سازمانی")
    public ApiResponse<List<Map<String, Object>>> getSoftwareByUnit() {
        return ApiResponse.ok(List.of());
    }
}
