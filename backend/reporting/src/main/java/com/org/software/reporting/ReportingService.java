package com.org.software.reporting;

import com.org.software.checklist.entity.ChecklistTemplate;
import com.org.software.checklist.repository.ChecklistTemplateRepository;
import com.org.software.reporting.ReportDtos.DashboardReport;
import com.org.software.reporting.ReportDtos.HighRiskItem;
import com.org.software.reporting.ReportDtos.ImportanceCount;
import com.org.software.reporting.ReportDtos.LifecycleCount;
import com.org.software.reporting.ReportDtos.RecentSoftware;
import com.org.software.reporting.ReportDtos.ReportExportData;
import com.org.software.reporting.ReportDtos.TechnicalDebtItem;
import com.org.software.reporting.ReportDtos.TechnicalDebtReport;
import com.org.software.reporting.ReportDtos.TechnologyCount;
import com.org.software.reporting.ReportDtos.UnitCount;
import com.org.software.risk.Risk;
import com.org.software.risk.RiskRepository;
import com.org.software.software.entity.Software;
import com.org.software.software.repository.SoftwareRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Builds management reports, analytical aggregates and exports from the live database.
 */
@Service
@Transactional(readOnly = true)
public class ReportingService {

    static final String STATUS_PROPOSED = "پیشنهادی";
    static final String STATUS_OPERATIONAL = "عملیاتی";
    static final String STATUS_IN_PROGRESS_PREFIX = "در حال";
    static final Set<String> RETIRED_OR_STOPPED = Set.of("بازنشسته", "متوقف‌شده");
    static final String UNKNOWN = "نامشخص";

    private static final Set<String> TERMINAL_RISK_STATUSES = Set.of("closed", "mitigated", "resolved");
    private static final Set<String> TERMINAL_DEBT_STATUSES = Set.of("resolved", "closed", "done", "cancelled");

    private static final String TECHNOLOGY_DISTRIBUTION_SQL = """
            SELECT tc.name AS technology, tc.category AS category, COUNT(DISTINCT st.software_id) AS usage_count
            FROM software_technology st
            JOIN technology_catalog tc ON tc.id = st.technology_id
            JOIN software s ON s.id = st.software_id
            WHERE st.is_active = TRUE AND tc.is_active = TRUE AND s.is_active = TRUE
            GROUP BY tc.name, tc.category
            ORDER BY usage_count DESC, tc.name ASC
            """;

    private static final String TECHNICAL_DEBT_SQL = """
            SELECT td.id::text AS id, td.title, td.description, td.debt_type, td.technical_impact,
                   td.estimated_fix_cost, td.priority, td.owner, td.plan_date, td.status,
                   s.code AS software_code, s.name_fa AS software_name
            FROM technical_debt td
            LEFT JOIN software s ON s.id = td.software_id
            WHERE td.is_active = TRUE
            ORDER BY td.estimated_fix_cost DESC NULLS LAST, td.title ASC
            """;

    private static final RowMapper<TechnicalDebtItem> TECHNICAL_DEBT_ROW_MAPPER = (rs, rowNum) -> {
        java.sql.Date planDate = rs.getDate("plan_date");
        return new TechnicalDebtItem(
                rs.getString("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("debt_type"),
                rs.getString("technical_impact"),
                rs.getBigDecimal("estimated_fix_cost"),
                rs.getString("priority"),
                rs.getString("owner"),
                planDate == null ? null : planDate.toLocalDate(),
                rs.getString("status"),
                rs.getString("software_code"),
                rs.getString("software_name")
        );
    };

    private final SoftwareRepository softwareRepository;
    private final ChecklistTemplateRepository checklistTemplateRepository;
    private final RiskRepository riskRepository;
    private final JdbcTemplate jdbcTemplate;

    public ReportingService(SoftwareRepository softwareRepository,
                            ChecklistTemplateRepository checklistTemplateRepository,
                            RiskRepository riskRepository,
                            JdbcTemplate jdbcTemplate) {
        this.softwareRepository = softwareRepository;
        this.checklistTemplateRepository = checklistTemplateRepository;
        this.riskRepository = riskRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public DashboardReport getDashboard() {
        List<Software> software = softwareRepository.findByIsActiveTrue();
        long templateCount = checklistTemplateRepository.countByIsActiveTrue();
        long total = software.size();

        long operational = software.stream()
                .filter(s -> STATUS_OPERATIONAL.equals(s.getLifecycleStatus()))
                .count();
        long inProgress = software.stream()
                .filter(s -> s.getLifecycleStatus() != null
                        && s.getLifecycleStatus().contains(STATUS_IN_PROGRESS_PREFIX))
                .count();
        long retiredOrStopped = software.stream()
                .filter(s -> s.getLifecycleStatus() != null
                        && RETIRED_OR_STOPPED.contains(s.getLifecycleStatus()))
                .count();
        long proposed = software.stream()
                .filter(s -> STATUS_PROPOSED.equals(s.getLifecycleStatus()))
                .count();

        Map<String, Long> statusCounts = new HashMap<>();
        Map<String, Long> importanceCounts = new HashMap<>();
        for (Software item : software) {
            String status = normalize(item.getLifecycleStatus());
            statusCounts.merge(status, 1L, Long::sum);
            String importance = normalize(item.getImportanceLevel());
            importanceCounts.merge(importance, 1L, Long::sum);
        }

        List<LifecycleCount> lifecycleDistribution = statusCounts.entrySet().stream()
                .map(entry -> new LifecycleCount(
                        entry.getKey(),
                        entry.getValue(),
                        total == 0 ? 0 : Math.round(entry.getValue() * 100.0 / total)))
                .sorted(Comparator.comparingLong(LifecycleCount::count).reversed()
                        .thenComparing(LifecycleCount::status))
                .toList();

        List<ImportanceCount> importanceDistribution = importanceCounts.entrySet().stream()
                .map(entry -> new ImportanceCount(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(ImportanceCount::count).reversed()
                        .thenComparing(ImportanceCount::level))
                .toList();

        List<RecentSoftware> recentSoftware = software.stream()
                .sorted(Comparator
                        .comparing(Software::getCreatedDate,
                                Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Software::getCode,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(5)
                .map(s -> new RecentSoftware(
                        s.getId(),
                        s.getCode(),
                        s.getNameFa(),
                        s.getNameEn(),
                        s.getLifecycleStatus(),
                        s.getImportanceLevel(),
                        s.getOwnerUnit(),
                        s.getCreatedDate()))
                .toList();

        return new DashboardReport(
                total,
                operational,
                inProgress,
                retiredOrStopped,
                proposed,
                templateCount,
                lifecycleDistribution,
                importanceDistribution,
                recentSoftware);
    }

    public List<UnitCount> getSoftwareByUnit() {
        List<Software> software = softwareRepository.findByIsActiveTrue();
        long total = software.size();
        Map<String, Long> counts = new HashMap<>();
        for (Software item : software) {
            counts.merge(normalize(item.getOwnerUnit()), 1L, Long::sum);
        }
        return counts.entrySet().stream()
                .map(entry -> new UnitCount(
                        entry.getKey(),
                        entry.getValue(),
                        total == 0 ? 0 : Math.round(entry.getValue() * 100.0 / total)))
                .sorted(Comparator.comparingLong(UnitCount::count).reversed()
                        .thenComparing(UnitCount::unit))
                .toList();
    }

    public List<TechnologyCount> getTechnologyDistribution() {
        return jdbcTemplate.query(
                TECHNOLOGY_DISTRIBUTION_SQL,
                (rs, rowNum) -> new TechnologyCount(
                        rs.getString("technology"),
                        rs.getString("category"),
                        rs.getLong("usage_count")));
    }

    public List<HighRiskItem> getHighRisks(double minScore) {
        return riskRepository.findAll().stream()
                .filter(risk -> risk.getRiskScore() != null && risk.getRiskScore() >= minScore)
                .filter(risk -> !isTerminalRiskStatus(risk.getStatus()))
                .sorted(Comparator
                        .comparing(Risk::getRiskScore, Comparator.reverseOrder())
                        .thenComparing(Risk::getId, Comparator.nullsLast(Long::compareTo)))
                .map(risk -> new HighRiskItem(
                        risk.getId(),
                        risk.getTitle(),
                        risk.getDescription(),
                        risk.getRiskScore(),
                        risk.getCategory(),
                        risk.getStatus(),
                        risk.getDetectedDate(),
                        risk.getMitigationDate(),
                        risk.getSoftware() == null ? null : risk.getSoftware().getCode(),
                        risk.getSoftware() == null ? null : risk.getSoftware().getNameFa()))
                .toList();
    }

    public TechnicalDebtReport getTechnicalDebts() {
        List<TechnicalDebtItem> items = jdbcTemplate.query(TECHNICAL_DEBT_SQL, TECHNICAL_DEBT_ROW_MAPPER);
        long openItems = items.stream()
                .filter(item -> !isTerminalDebtStatus(item.status()))
                .count();
        BigDecimal totalEstimatedCost = items.stream()
                .map(TechnicalDebtItem::estimatedFixCost)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new TechnicalDebtReport(items.size(), openItems, totalEstimatedCost, items);
    }

    public ReportExportData buildExport(String reportType) {
        String type = reportType == null ? "software" : reportType.trim().toLowerCase(Locale.ROOT);
        return switch (type) {
            case "checklist" -> buildChecklistExport();
            case "dashboard" -> buildDashboardExport();
            case "software" -> buildSoftwareExport();
            default -> {
                ReportExportData fallback = buildSoftwareExport();
                yield new ReportExportData("SoftwareProfile Report", "Software",
                        fallback.rows(), fallback.pdfLines());
            }
        };
    }

    private ReportExportData buildSoftwareExport() {
        List<Software> software = softwareRepository.findByIsActiveTrue().stream()
                .sorted(Comparator.comparing(Software::getCode,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("Code", "Name (FA)", "Name (EN)", "Owner Unit", "Lifecycle Status",
                "Importance", "Sensitivity", "Created Date"));
        for (Software item : software) {
            rows.add(List.of(
                    text(item.getCode()),
                    text(item.getNameFa()),
                    text(item.getNameEn()),
                    text(item.getOwnerUnit()),
                    text(item.getLifecycleStatus()),
                    text(item.getImportanceLevel()),
                    text(item.getSensitivityLevel()),
                    instantText(item.getCreatedDate())));
        }

        DashboardReport dashboard = getDashboard();
        List<String> pdfLines = new ArrayList<>();
        pdfLines.add("Total software: " + dashboard.totalSoftware());
        pdfLines.add("Operational: " + dashboard.operationalSoftware());
        pdfLines.add("In progress: " + dashboard.inProgressSoftware());
        pdfLines.add("Retired or stopped: " + dashboard.retiredOrStoppedSoftware());
        pdfLines.add("Proposed: " + dashboard.proposedSoftware());
        for (Software item : software) {
            String displayName = item.getNameEn() != null && !item.getNameEn().isBlank()
                    ? item.getNameEn()
                    : item.getNameFa();
            pdfLines.add(text(item.getCode()) + " | " + text(displayName)
                    + " | " + text(item.getLifecycleStatus()));
        }
        return new ReportExportData("Software Report", "Software", rows, pdfLines);
    }

    private ReportExportData buildChecklistExport() {
        List<ChecklistTemplate> templates = checklistTemplateRepository.findAll().stream()
                .filter(template -> Boolean.TRUE.equals(template.getIsActive()))
                .sorted(Comparator.comparing(ChecklistTemplate::getTitle,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("Title", "Version", "Active", "Created Date", "Description"));
        for (ChecklistTemplate template : templates) {
            rows.add(List.of(
                    text(template.getTitle()),
                    template.getVersion() == null ? "" : String.valueOf(template.getVersion()),
                    Boolean.TRUE.equals(template.getIsActive()) ? "true" : "false",
                    instantText(template.getCreatedDate()),
                    text(template.getDescription())));
        }

        List<String> pdfLines = new ArrayList<>();
        pdfLines.add("Total checklist templates: " + templates.size());
        for (int i = 0; i < templates.size(); i++) {
            ChecklistTemplate template = templates.get(i);
            pdfLines.add("Template " + (i + 1)
                    + " | version " + (template.getVersion() == null ? 0 : template.getVersion())
                    + " | active=" + Boolean.TRUE.equals(template.getIsActive())
                    + " | " + text(template.getTitle()));
        }
        return new ReportExportData("Checklist Report", "Checklist", rows, pdfLines);
    }

    private ReportExportData buildDashboardExport() {
        DashboardReport dashboard = getDashboard();
        List<List<String>> rows = new ArrayList<>();
        rows.add(List.of("Metric", "Value"));
        rows.add(List.of("Total Software", String.valueOf(dashboard.totalSoftware())));
        rows.add(List.of("Operational Software", String.valueOf(dashboard.operationalSoftware())));
        rows.add(List.of("In Progress Software", String.valueOf(dashboard.inProgressSoftware())));
        rows.add(List.of("Retired Or Stopped Software",
                String.valueOf(dashboard.retiredOrStoppedSoftware())));
        rows.add(List.of("Proposed Software", String.valueOf(dashboard.proposedSoftware())));
        rows.add(List.of("Checklist Template Count",
                String.valueOf(dashboard.checklistTemplateCount())));
        rows.add(List.of("Lifecycle Status", "Count", "Percent"));
        for (LifecycleCount item : dashboard.lifecycleDistribution()) {
            rows.add(List.of(item.status(), String.valueOf(item.count()), item.percent() + "%"));
        }

        List<String> pdfLines = new ArrayList<>();
        pdfLines.add("Total software: " + dashboard.totalSoftware());
        pdfLines.add("Operational: " + dashboard.operationalSoftware());
        pdfLines.add("In progress: " + dashboard.inProgressSoftware());
        pdfLines.add("Retired or stopped: " + dashboard.retiredOrStoppedSoftware());
        pdfLines.add("Proposed: " + dashboard.proposedSoftware());
        pdfLines.add("Checklist templates: " + dashboard.checklistTemplateCount());
        return new ReportExportData("Dashboard Report", "Dashboard", rows, pdfLines);
    }

    private static boolean isTerminalRiskStatus(String status) {
        if (status == null) {
            return false;
        }
        return TERMINAL_RISK_STATUSES.contains(status.trim().toLowerCase(Locale.ROOT));
    }

    private static boolean isTerminalDebtStatus(String status) {
        if (status == null) {
            return false;
        }
        return TERMINAL_DEBT_STATUSES.contains(status.trim().toLowerCase(Locale.ROOT));
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? UNKNOWN : value.trim();
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    private static String instantText(LocalDateTime value) {
        return value == null ? "" : value.toString();
    }
}
