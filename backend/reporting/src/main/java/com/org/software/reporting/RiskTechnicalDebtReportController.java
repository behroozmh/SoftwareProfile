package com.org.software.reporting;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reporting/risk-debt")
public class RiskTechnicalDebtReportController {

    @GetMapping
    public Map<String, Object> getRiskTechnicalDebtReportData() {
        return Map.of(
            "route", "risk-debt-report",
            "message", "Risk and technical debt report API - Phase 4 R4-03B"
        );
    }
}