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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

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

    private static final String DASHBOARD_SUMMARY_SQL = """
            SELECT COUNT(*) AS total,
                   COUNT(*) FILTER (WHERE lifecycle_status = 'عملیاتی') AS operational,
                   COUNT(*) FILTER (WHERE lifecycle_status LIKE '%در حال%') AS in_progress,
                   COUNT(*) FILTER (WHERE lifecycle_status IN ('بازنشسته', 'متوقف‌شده')) AS retired_or_stopped,
                   COUNT(*) FILTER (WHERE lifecycle_status = 'پیشنهادی') AS proposed,
                   (SELECT COUNT(*) FROM checklist_template WHERE is_active = TRUE) AS checklist_template_count
            FROM software
            WHERE is_active = TRUE
            """;

    private static final String DASHBOARD_LIFECYCLE_SQL = """
            SELECT COALESCE(NULLIF(TRIM(lifecycle_status), ''), 'نامشخص') AS status,
                   COUNT(*) AS item_count
            FROM software
            WHERE is_active = TRUE
            GROUP BY 1
            """;

    private static final String DASHBOARD_IMPORTANCE_SQL = """
            SELECT COALESCE(NULLIF(TRIM(importance_level), ''), 'نامشخص') AS level,
                   COUNT(*) AS item_count
            FROM software
            WHERE is_active = TRUE
            GROUP BY 1
            """;

    private static final String DASHBOARD_RECENT_SQL = """
            SELECT id, code, name_fa, name_en, lifecycle_status, importance_level, owner_unit, created_date
            FROM software
            WHERE is_active = TRUE
            ORDER BY created_date DESC NULLS LAST, code ASC NULLS LAST
            LIMIT 5
            """;

    private static final String SOFTWARE_BY_UNIT_SQL = """
            SELECT COALESCE(NULLIF(TRIM(owner_unit), ''), 'نامشخص') AS unit,
                   COUNT(*) AS item_count
            FROM software
            WHERE is_active = TRUE
            GROUP BY 1
            """;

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
    private final String dashboardSummarySql;
    private final String dashboardLifecycleSql;
    private final String dashboardImportanceSql;
    private final String dashboardRecentSql;
    private final String softwareByUnitSql;
    private final String technologyDistributionSql;
    private final String technicalDebtSql;

    @Autowired
    public ReportingService(SoftwareRepository softwareRepository,
                            ChecklistTemplateRepository checklistTemplateRepository,
                            RiskRepository riskRepository,
                            JdbcTemplate jdbcTemplate,
                            DashboardQueryOptimizer queryOptimizer) {
        this.softwareRepository = softwareRepository;
        this.checklistTemplateRepository = checklistTemplateRepository;
        this.riskRepository = riskRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.dashboardSummarySql = queryOptimizer.optimizeQuery(DASHBOARD_SUMMARY_SQL);
        this.dashboardLifecycleSql = queryOptimizer.optimizeQuery(DASHBOARD_LIFECYCLE_SQL);
        this.dashboardImportanceSql = queryOptimizer.optimizeQuery(DASHBOARD_IMPORTANCE_SQL);
        this.dashboardRecentSql = queryOptimizer.optimizeQuery(DASHBOARD_RECENT_SQL);
        this.softwareByUnitSql = queryOptimizer.optimizeQuery(SOFTWARE_BY_UNIT_SQL);
        this.technologyDistributionSql = queryOptimizer.optimizeQuery(TECHNOLOGY_DISTRIBUTION_SQL);
        this.technicalDebtSql = queryOptimizer.optimizeQuery(TECHNICAL_DEBT_SQL);
    }

    public ReportingService(SoftwareRepository softwareRepository,
                            ChecklistTemplateRepository checklistTemplateRepository,
                            RiskRepository riskRepository,
                            JdbcTemplate jdbcTemplate) {
        this(softwareRepository, checklistTemplateRepository, riskRepository, jdbcTemplate,
                new DashboardQueryOptimizer());
    }

    public DashboardReport getDashboard() {
        Map<String, Object> summary = jdbcTemplate.queryForMap(dashboardSummarySql);
        long total = number(summary.get("total"));
        long operational = number(summary.get("operational"));
        long inProgress = number(summary.get("in_progress"));
        long retiredOrStopped = number(summary.get("retired_or_stopped"));
        long proposed = number(summary.get("proposed"));
        long templateCount = number(summary.get("checklist_template_count"));

        List<LifecycleCount> lifecycleDistribution = jdbcTemplate.query(
                        dashboardLifecycleSql,
                        (rs, rowNum) -> new LifecycleCount(
                                rs.getString("status"),
                                rs.getLong("item_count"),
                                0L))
                .stream()
                .map(item -> new LifecycleCount(
                        item.status(),
                        item.count(),
                        percent(item.count(), total)))
                .sorted(Comparator.comparingLong(LifecycleCount::count).reversed()
                        .thenComparing(LifecycleCount::status))
                .toList();

        List<ImportanceCount> importanceDistribution = jdbcTemplate.query(
                        dashboardImportanceSql,
                        (rs, rowNum) -> new ImportanceCount(
                                rs.getString("level"),
                                rs.getLong("item_count")))
                .stream()
                .sorted(Comparator.comparingLong(ImportanceCount::count).reversed()
                        .thenComparing(ImportanceCount::level))
                .toList();

        List<RecentSoftware> recentSoftware = jdbcTemplate.query(
                dashboardRecentSql,
                (rs, rowNum) -> {
                    java.sql.Timestamp created = rs.getTimestamp("created_date");
                    return new RecentSoftware(
                            rs.getObject("id", UUID.class),
                            rs.getString("code"),
                            rs.getString("name_fa"),
                            rs.getString("name_en"),
                            rs.getString("lifecycle_status"),
                            rs.getString("importance_level"),
                            rs.getString("owner_unit"),
                            created == null ? null : created.toLocalDateTime());
                });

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
        List<UnitCount> rows = jdbcTemplate.query(
                softwareByUnitSql,
                (rs, rowNum) -> new UnitCount(
                        rs.getString("unit"),
                        rs.getLong("item_count"),
                        0L));
        long total = rows.stream().mapToLong(UnitCount::count).sum();
        return rows.stream()
                .map(row -> new UnitCount(
                        row.unit(),
                        row.count(),
                        percent(row.count(), total)))
                .sorted(Comparator.comparingLong(UnitCount::count).reversed()
                        .thenComparing(UnitCount::unit))
                .toList();
    }

    public List<TechnologyCount> getTechnologyDistribution() {
        return jdbcTemplate.query(
                technologyDistributionSql,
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
        List<TechnicalDebtItem> items = jdbcTemplate.query(technicalDebtSql, TECHNICAL_DEBT_ROW_MAPPER);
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

    private static long number(Object value) {
        return value instanceof Number number ? number.longValue() : 0L;
    }

    private static long percent(long count, long total) {
        return total == 0 ? 0 : Math.round(count * 100.0 / total);
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    private static String instantText(LocalDateTime value) {
        return value == null ? "" : value.toString();
    }
}
