package com.org.software.reporting;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reporting/analytical")
public class AnalyticalReportController {

    @GetMapping
    public Map<String, Object> getAnalyticalReportData() {
        return Map.of(
            "route", "analytical-report",
            "message", "Analytical report API - Phase 4 R4-02B"
        );
    }
}