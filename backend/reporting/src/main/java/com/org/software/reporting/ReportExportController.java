package com.org.software.reporting;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/reports/export")
@Tag(name = "Reporting", description = "داشبورد و گزارش‌های مدیریتی")
public class ReportExportController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ExcelExportService excelExportService;
    private final PdfExportService pdfExportService;

    public ReportExportController(ExcelExportService excelExportService, PdfExportService pdfExportService) {
        this.excelExportService = excelExportService;
        this.pdfExportService = pdfExportService;
    }

    @GetMapping("/excel")
    @Operation(summary = "خروجی Excel گزارش")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(defaultValue = "software") String reportType) {
        String title = reportTitle(reportType);
        List<List<String>> rows = List.of(
                List.of("Report", "Type", "Value"),
                List.of(title, reportType, "0")
        );
        byte[] content = excelExportService.exportToExcel(title, rows);
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + reportType + "-report.xlsx\"")
                .body(content);
    }

    @GetMapping("/pdf")
    @Operation(summary = "خروجی PDF گزارش")
    public ResponseEntity<byte[]> exportPdf(@RequestParam(defaultValue = "software") String reportType) {
        String title = reportTitle(reportType);
        List<String> lines = Map.of(
                "software", List.of("Software report", "Total software: 0"),
                "checklist", List.of("Checklist report", "Total templates: 0"),
                "dashboard", List.of("Dashboard report", "Total software: 0")
        ).getOrDefault(reportType, List.of("Report type: " + reportType));
        byte[] content = pdfExportService.exportToPdf(title, lines);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + reportType + "-report.pdf\"")
                .body(content);
    }

    private String reportTitle(String reportType) {
        return switch (reportType) {
            case "software" -> "Software Report";
            case "checklist" -> "Checklist Report";
            case "dashboard" -> "Dashboard Report";
            default -> "SoftwareProfile Report";
        };
    }
}
