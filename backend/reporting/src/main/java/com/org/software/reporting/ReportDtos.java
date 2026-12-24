package com.org.software.reporting;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response and export payloads produced by the reporting module.
 */
public final class ReportDtos {

    private ReportDtos() {
    }

    public record DashboardReport(
            long totalSoftware,
            long operationalSoftware,
            long inProgressSoftware,
            long retiredOrStoppedSoftware,
            long proposedSoftware,
            long checklistTemplateCount,
            List<LifecycleCount> lifecycleDistribution,
            List<ImportanceCount> importanceDistribution,
            List<RecentSoftware> recentSoftware
    ) {
    }

    public record LifecycleCount(String status, long count, long percent) {
    }

    public record ImportanceCount(String level, long count) {
    }

    public record RecentSoftware(
            UUID id,
            String code,
            String nameFa,
            String nameEn,
            String lifecycleStatus,
            String importanceLevel,
            String ownerUnit,
            LocalDateTime createdDate
    ) {
    }

    public record UnitCount(String unit, long count, long percent) {
    }

    public record TechnologyCount(String technology, String category, long count) {
    }

    public record HighRiskItem(
            Long id,
            String title,
            String description,
            Double riskScore,
            String category,
            String status,
            LocalDate detectedDate,
            LocalDate mitigationDate,
            String softwareCode,
            String softwareName
    ) {
    }

    public record TechnicalDebtItem(
            String id,
            String title,
            String description,
            String debtType,
            String technicalImpact,
            BigDecimal estimatedFixCost,
            String priority,
            String owner,
            LocalDate planDate,
            String status,
            String softwareCode,
            String softwareName
    ) {
    }

    public record TechnicalDebtReport(
            long totalItems,
            long openItems,
            BigDecimal totalEstimatedCost,
            List<TechnicalDebtItem> items
    ) {
    }

    public record ReportExportData(
            String title,
            String sheetName,
            List<List<String>> rows,
            List<String> pdfLines
    ) {
    }
}
