package com.org.software.reporting;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/reporting/dashboard")
public class DashboardController {

    @GetMapping
    public Map<String, Object> getDashboardData() {
        return Map.of(
            "route", "dashboard",
            "message", "Dashboard aggregation API - Phase 4 R4-01B"
        );
    }
}