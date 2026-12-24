package com.org.software.reporting;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Generates a small, valid PDF document using the built-in Type1 Helvetica font.
 * The generated document is intentionally minimal (ASCII text) and is suitable
 * for automated report exports and tests.
 */
@Service
public class PdfExportService {

    public byte[] exportToPdf(String title, List<String> lines) {
        List<String> content = new ArrayList<>();
        content.add(title == null ? "SoftwareProfile Report" : title);
        if (lines != null) {
            content.addAll(lines);
        }
        String stream = buildContentStream(content);
        int streamLength = stream.getBytes(StandardCharsets.ISO_8859_1).length;

        List<String> objects = new ArrayList<>();
        objects.add("<< /Type /Catalog /Pages 2 0 R >>");
        objects.add("<< /Type /Pages /Kids [3 0 R] /Count 1 >>");
        objects.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                + "/Resources << /Font << /F1 5 0 R >> >> /Contents 4 0 R >>");
        objects.add("<< /Length " + streamLength + " >>\nstream\n" + stream + "\nendstream");
        objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");

        StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
        List<Integer> offsets = new ArrayList<>();
        for (int i = 0; i < objects.size(); i++) {
            offsets.add(pdf.toString().getBytes(StandardCharsets.ISO_8859_1).length);
            pdf.append(i + 1).append(" 0 obj\n").append(objects.get(i)).append("\nendobj\n");
        }
        int xrefOffset = pdf.toString().getBytes(StandardCharsets.ISO_8859_1).length;
        pdf.append("xref\n0 ").append(objects.size() + 1).append("\n");
        pdf.append("0000000000 65535 f \n");
        for (Integer offset : offsets) {
            pdf.append(String.format("%010d 00000 n \n", offset));
        }
        pdf.append("trailer << /Size ").append(objects.size() + 1).append(" /Root 1 0 R >>\n")
                .append("startxref\n").append(xrefOffset).append("\n%%EOF");
        return pdf.toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    private String buildContentStream(List<String> lines) {
        StringBuilder stream = new StringBuilder("BT /F1 12 Tf 40 800 Td 16 TL\n");
        for (String line : lines) {
            stream.append("(").append(escapePdf(sanitizeAscii(line))).append(") Tj T*\n");
        }
        stream.append("ET");
        return stream.toString();
    }

    private String sanitizeAscii(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(value.length());
        for (char ch : value.toCharArray()) {
            sb.append(ch >= 32 && ch <= 126 ? ch : '?');
        }
        return sb.toString();
    }

    private String escapePdf(String value) {
        return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }
}
