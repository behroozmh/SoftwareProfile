package com.org.software.reporting;

import com.org.software.reporting.ReportDtos.ReportExportData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/reports/export")
@Tag(name = "Reporting", description = "Management dashboard and portfolio reports")
public class ReportExportController {

    private static final MediaType XLSX =
            MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

    private final ReportingService reportingService;
    private final ExcelExportService excelExportService;
    private final PdfExportService pdfExportService;

    public ReportExportController(ReportingService reportingService,
                                  ExcelExportService excelExportService,
                                  PdfExportService pdfExportService) {
        this.reportingService = reportingService;
        this.excelExportService = excelExportService;
        this.pdfExportService = pdfExportService;
    }

    @GetMapping("/excel")
    @Operation(summary = "Export report data to an Excel workbook")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(defaultValue = "software") String reportType) {
        ReportExportData data = reportingService.buildExport(reportType);
        byte[] content = excelExportService.exportToExcel(data.sheetName(), data.rows());
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + safeFileType(reportType) + "-report.xlsx\"")
                .body(content);
    }

    @GetMapping("/pdf")
    @Operation(summary = "Export report data to a PDF document")
    public ResponseEntity<byte[]> exportPdf(@RequestParam(defaultValue = "software") String reportType) {
        ReportExportData data = reportingService.buildExport(reportType);
        byte[] content = pdfExportService.exportToPdf(data.title(), data.pdfLines());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + safeFileType(reportType) + "-report.pdf\"")
                .body(content);
    }

    private String safeFileType(String reportType) {
        String normalized = reportType == null ? "" : reportType.trim().toLowerCase();
        String safe = normalized.replaceAll("[^a-z0-9_-]", "");
        return safe.isBlank() ? "report" : safe;
    }
}
