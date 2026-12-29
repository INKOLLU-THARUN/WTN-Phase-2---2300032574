package com.agrimarket.order.service;

import com.agrimarket.order.service.AnalyticsService.AnalyticsResponse;
import com.agrimarket.order.service.AnalyticsService.OrderSummaryRow;
import com.agrimarket.order.service.AnalyticsService.PeriodMetric;
import com.agrimarket.order.service.AnalyticsService.ProductMetric;
import com.agrimarket.order.service.AnalyticsService.SupplierMetric;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Vector-layout multi-page PDF 1.4 report generator using standard Type1 Helvetica
 * and Helvetica-Bold fonts (works 100% offline with zero external dependencies).
 *
 * Features:
 * - AgriBharat branded forest-green header banner and gold accent line
 * - User/business info, role, generation timestamp (IST), period & applied filters
 * - Executive summary KPI cards
 * - Properly X-aligned tables with alternating row shading and totals/subtotals
 * - Automatic page breaks with repeated table headers on continuation pages
 * - Consistent footer with "Page X of Y" numbering on every page
 */
@Component
public class AnalyticsPdfGenerator {

    private static final float PAGE_WIDTH = 595f;   // A4 width (pt)
    private static final float PAGE_HEIGHT = 842f;  // A4 height (pt)
    private static final float MARGIN_X = 36f;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2);
    private static final float BOTTOM_MARGIN = 52f;
    private static final float TOP_START = PAGE_HEIGHT - 36f;
    private static final float ROW_HEIGHT = 17f;
    private static final float HEADER_ROW_HEIGHT = 19f;

    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter DATE_TIME_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a 'IST'").withZone(IST);
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd MMM yyyy").withZone(IST);

    public byte[] generatePdf(AnalyticsResponse report, String userName) {
        return generatePdf(report, userName, null);
    }

    public byte[] generatePdf(AnalyticsResponse report, String userName, String userEmail) {
        PdfBuilder doc = new PdfBuilder();
        String role = report.getRole() != null ? report.getRole() : "USER";
        boolean isFarmer = "FARMER".equals(role);
        String title = switch (role) {
            case "FARMER" -> "Farmer Sales & Fulfilment Report";
            case "WHOLESALER" -> "Wholesaler Procurement Report";
            case "RETAILER" -> "Retailer Purchase Analytics Report";
            case "ADMIN" -> "Platform Operations Analytics Report";
            default -> "Customer Spending Analytics Report";
        };
        String generatedText = formatInstant(report.getGeneratedAt(), true);

        // 1. Branded Header Banner
        doc.drawRectFill(MARGIN_X, doc.y - 54f, CONTENT_WIDTH, 54f, 0.106f, 0.263f, 0.196f); // #1B4332
        doc.drawRectFill(MARGIN_X, doc.y - 57f, CONTENT_WIDTH, 3f, 0.855f, 0.647f, 0.125f);  // gold accent
        doc.drawText("F2", 16f, MARGIN_X + 14f, doc.y - 24f, "AgriBharat  |  " + title, 1f, 1f, 1f);
        doc.drawText("F1", 9f, MARGIN_X + 14f, doc.y - 42f,
                "Direct Farm Trade Marketplace  -  Verified Transaction & Analytics Statement", 0.88f, 0.94f, 0.90f);
        doc.y -= 70f;

        // 2. Metadata / Filters Card
        doc.drawRectFillStroke(MARGIN_X, doc.y - 54f, CONTENT_WIDTH, 54f,
                0.969f, 0.976f, 0.961f, 0.80f, 0.86f, 0.82f);
        String displayName = (userName != null && !userName.isBlank()) ? userName : role;
        String userLine = userEmail != null && !userEmail.isBlank()
                ? displayName + " (" + userEmail + ")"
                : displayName;
        doc.drawText("F2", 8.5f, MARGIN_X + 10f, doc.y - 16f, "Account:", 0.11f, 0.26f, 0.20f);
        doc.drawText("F1", 8.5f, MARGIN_X + 62f, doc.y - 16f, truncate(userLine, 50), 0.15f, 0.15f, 0.15f);
        doc.drawText("F2", 8.5f, MARGIN_X + 310f, doc.y - 16f, "Role:", 0.11f, 0.26f, 0.20f);
        doc.drawText("F1", 8.5f, MARGIN_X + 345f, doc.y - 16f, role, 0.15f, 0.15f, 0.15f);

        doc.drawText("F2", 8.5f, MARGIN_X + 10f, doc.y - 31f, "Generated:", 0.11f, 0.26f, 0.20f);
        doc.drawText("F1", 8.5f, MARGIN_X + 62f, doc.y - 31f, generatedText, 0.15f, 0.15f, 0.15f);
        doc.drawText("F2", 8.5f, MARGIN_X + 310f, doc.y - 31f, "Period:", 0.11f, 0.26f, 0.20f);
        doc.drawText("F1", 8.5f, MARGIN_X + 345f, doc.y - 31f, report.getPeriod() != null ? report.getPeriod() : "MONTHLY", 0.15f, 0.15f, 0.15f);

        String dateRange = (report.getStartDate() != null ? report.getStartDate() : "All")
                + " to " + (report.getEndDate() != null ? report.getEndDate() : "All");
        String filtersLine = "Dates: " + dateRange
                + "  |  Status: " + (report.getStatus() != null ? report.getStatus() : "ALL")
                + (report.getProductId() != null ? "  |  Product ID: #" + report.getProductId() : "  |  Product: ALL");
        doc.drawText("F2", 8.5f, MARGIN_X + 10f, doc.y - 46f, "Filters:", 0.11f, 0.26f, 0.20f);
        doc.drawText("F1", 8.5f, MARGIN_X + 62f, doc.y - 46f, truncate(filtersLine, 82), 0.15f, 0.15f, 0.15f);
        doc.y -= 68f;

        // 3. Executive Summary KPI Cards
        doc.drawSectionTitle("Executive Summary");
        float gap = 8f;
        float cardW = (CONTENT_WIDTH - gap * 3) / 4f;
        float cardH = 44f;
        String[] kpiLabels = {
                isFarmer ? "TOTAL SALES REVENUE" : "TOTAL EXPENDITURE",
                isFarmer ? "ORDERS RECEIVED" : "TOTAL ORDERS",
                isFarmer ? "QUANTITY SOLD" : "QUANTITY PURCHASED",
                "AVG ORDER VALUE"
        };
        String[] kpiValues = {
                formatInr(report.getTotalAmount()),
                String.valueOf(report.getTotalOrders()),
                formatNumber(report.getTotalQuantity()),
                formatInr(report.getAverageOrderValue())
        };
        for (int i = 0; i < 4; i++) {
            float x = MARGIN_X + i * (cardW + gap);
            doc.drawRectFillStroke(x, doc.y - cardH, cardW, cardH,
                    1f, 1f, 1f, 0.78f, 0.85f, 0.80f);
            doc.drawRectFill(x, doc.y - 3f, cardW, 3f, 0.106f, 0.263f, 0.196f);
            doc.drawText("F2", 6.8f, x + 8f, doc.y - 16f, kpiLabels[i], 0.35f, 0.42f, 0.37f);
            doc.drawText("F2", 11f, x + 8f, doc.y - 33f, kpiValues[i], 0.106f, 0.263f, 0.196f);
        }
        doc.y -= (cardH + 16f);

        // 4. Period-wise Analysis Table
        if (report.getPeriodSeries() != null && !report.getPeriodSeries().isEmpty()) {
            String sectionTitle = "Period Analysis (" + (report.getPeriod() != null ? report.getPeriod() : "MONTHLY") + ")";
            float[] cols = {MARGIN_X + 8f, MARGIN_X + 185f, MARGIN_X + 290f, MARGIN_X + 410f};
            String[] headers = {"Period", "Orders", "Quantity", "Amount (INR)"};
            doc.ensureSpace(64f);
            doc.drawSectionTitle(sectionTitle);
            doc.drawTableHeader(headers, cols);

            BigDecimal subAmount = BigDecimal.ZERO;
            BigDecimal subQty = BigDecimal.ZERO;
            long subOrders = 0;
            int idx = 0;
            for (PeriodMetric pm : report.getPeriodSeries()) {
                if (!doc.hasSpace(ROW_HEIGHT + 24f)) {
                    doc.newPage();
                    doc.drawSectionTitle(sectionTitle + " (Continued)");
                    doc.drawTableHeader(headers, cols);
                }
                doc.drawTableRow(new String[]{
                        pm.getLabel(),
                        String.valueOf(pm.getOrderCount()),
                        formatNumber(pm.getQuantity()),
                        formatInr(pm.getAmount())
                }, cols, idx++ % 2 == 1);
                subAmount = subAmount.add(safe(pm.getAmount()));
                subQty = subQty.add(safe(pm.getQuantity()));
                subOrders += pm.getOrderCount();
            }
            doc.drawTotalRow(new String[]{"Subtotal (Active/Completed)", String.valueOf(subOrders), formatNumber(subQty), formatInr(subAmount)}, cols);
            doc.y -= 14f;
        }

        // 5. Product-wise Analysis Table
        if (report.getProductBreakdown() != null && !report.getProductBreakdown().isEmpty()) {
            String sectionTitle = isFarmer ? "Product-wise Sales Breakdown" : "Product-wise Spending Breakdown";
            float[] cols = {MARGIN_X + 8f, MARGIN_X + 225f, MARGIN_X + 305f, MARGIN_X + 410f};
            String[] headers = {"Product", "Orders", "Quantity", "Amount (INR)"};
            doc.ensureSpace(64f);
            doc.drawSectionTitle(sectionTitle);
            doc.drawTableHeader(headers, cols);

            BigDecimal subAmount = BigDecimal.ZERO;
            BigDecimal subQty = BigDecimal.ZERO;
            int idx = 0;
            for (ProductMetric p : report.getProductBreakdown()) {
                if (!doc.hasSpace(ROW_HEIGHT + 24f)) {
                    doc.newPage();
                    doc.drawSectionTitle(sectionTitle + " (Continued)");
                    doc.drawTableHeader(headers, cols);
                }
                doc.drawTableRow(new String[]{
                        truncate(p.getProductName(), 34),
                        String.valueOf(p.getOrderCount()),
                        formatNumber(p.getQuantity()) + " " + (p.getUnit() != null ? p.getUnit() : ""),
                        formatInr(p.getAmount())
                }, cols, idx++ % 2 == 1);
                subAmount = subAmount.add(safe(p.getAmount()));
                subQty = subQty.add(safe(p.getQuantity()));
            }
            doc.drawTotalRow(new String[]{"Product Subtotal", "-", formatNumber(subQty), formatInr(subAmount)}, cols);
            doc.y -= 14f;
        }

        // 6. Supplier / Farmer-wise Analysis Table (for Buyers/Retailers/Wholesalers/Admin)
        if (!isFarmer && report.getSupplierBreakdown() != null && !report.getSupplierBreakdown().isEmpty()) {
            String sectionTitle = "Farmer / Supplier-wise Analysis";
            float[] cols = {MARGIN_X + 8f, MARGIN_X + 235f, MARGIN_X + 320f, MARGIN_X + 410f};
            String[] headers = {"Farmer / Supplier", "Orders", "Quantity", "Amount (INR)"};
            doc.ensureSpace(64f);
            doc.drawSectionTitle(sectionTitle);
            doc.drawTableHeader(headers, cols);

            BigDecimal subAmount = BigDecimal.ZERO;
            int idx = 0;
            for (SupplierMetric s : report.getSupplierBreakdown()) {
                if (!doc.hasSpace(ROW_HEIGHT + 24f)) {
                    doc.newPage();
                    doc.drawSectionTitle(sectionTitle + " (Continued)");
                    doc.drawTableHeader(headers, cols);
                }
                doc.drawTableRow(new String[]{
                        truncate(s.getFarmerName(), 36),
                        String.valueOf(s.getOrderCount()),
                        formatNumber(s.getQuantity()),
                        formatInr(s.getAmount())
                }, cols, idx++ % 2 == 1);
                subAmount = subAmount.add(safe(s.getAmount()));
            }
            doc.drawTotalRow(new String[]{"Supplier Subtotal", "-", "-", formatInr(subAmount)}, cols);
            doc.y -= 14f;
        }

        // 7. Order Status Summary
        if (report.getStatusBreakdown() != null && !report.getStatusBreakdown().isEmpty()) {
            String sectionTitle = "Order Status Summary";
            float[] cols = {MARGIN_X + 8f, MARGIN_X + 340f};
            String[] headers = {"Order Status", "Order Count"};
            doc.ensureSpace(64f);
            doc.drawSectionTitle(sectionTitle);
            doc.drawTableHeader(headers, cols);

            long statusTotal = 0;
            int idx = 0;
            for (Map.Entry<String, Long> e : report.getStatusBreakdown().entrySet()) {
                if (!doc.hasSpace(ROW_HEIGHT + 24f)) {
                    doc.newPage();
                    doc.drawSectionTitle(sectionTitle + " (Continued)");
                    doc.drawTableHeader(headers, cols);
                }
                doc.drawTableRow(new String[]{
                        e.getKey().replace('_', ' '),
                        String.valueOf(e.getValue())
                }, cols, idx++ % 2 == 1);
                statusTotal += e.getValue();
            }
            doc.drawTotalRow(new String[]{"Total Orders", String.valueOf(statusTotal)}, cols);
            doc.y -= 14f;
        }

        // 8. Detailed Transaction History Table
        String txTitle = "Detailed Transaction History";
        float[] txCols = {MARGIN_X + 6f, MARGIN_X + 122f, MARGIN_X + 205f, MARGIN_X + 312f, MARGIN_X + 382f, MARGIN_X + 432f};
        String[] txHeaders = {"Order #", "Date", isFarmer ? "Buyer" : "Supplier", "Status", "Qty", "Amount (INR)"};
        doc.ensureSpace(64f);
        doc.drawSectionTitle(txTitle);
        doc.drawTableHeader(txHeaders, txCols);

        if (report.getOrderHistory() == null || report.getOrderHistory().isEmpty()) {
            doc.drawText("F1", 9f, MARGIN_X + 10f, doc.y - 14f,
                    "No transactions found matching the selected filters.", 0.40f, 0.40f, 0.40f);
            doc.y -= 24f;
        } else {
            BigDecimal txTotal = BigDecimal.ZERO;
            BigDecimal txQty = BigDecimal.ZERO;
            int idx = 0;
            for (OrderSummaryRow row : report.getOrderHistory()) {
                if (!doc.hasSpace(ROW_HEIGHT + 26f)) {
                    doc.newPage();
                    doc.drawSectionTitle(txTitle + " (Continued)");
                    doc.drawTableHeader(txHeaders, txCols);
                }
                doc.drawTableRow(new String[]{
                        truncate(row.getOrderNumber(), 20),
                        formatInstant(row.getCreatedAt() != null ? row.getCreatedAt().toString() : null, false),
                        truncate(row.getCounterpartyName(), 18),
                        truncate(row.getStatus() != null ? row.getStatus().replace('_', ' ') : "", 13),
                        formatNumber(row.getTotalQuantity()),
                        formatInr(row.getAmount())
                }, txCols, idx++ % 2 == 1);
                if (!"CANCELLED".equals(row.getStatus()) && !"PAYMENT_FAILED".equals(row.getStatus())) {
                    txTotal = txTotal.add(safe(row.getAmount()));
                    txQty = txQty.add(safe(row.getTotalQuantity()));
                }
            }
            doc.drawTotalRow(new String[]{
                    "Grand Total (" + report.getOrderHistory().size() + " orders)", "", "", "",
                    formatNumber(txQty), formatInr(txTotal)
            }, txCols);
        }

        // Add Page X of Y footers across every page
        return doc.finish("AgriBharat Marketplace  |  Generated " + generatedText);
    }

    private String formatInr(BigDecimal val) {
        DecimalFormatSymbols syms = new DecimalFormatSymbols(Locale.ENGLISH);
        DecimalFormat df = new DecimalFormat("#,##0.00", syms);
        return "INR " + df.format(safe(val));
    }

    private String formatNumber(BigDecimal val) {
        DecimalFormat df = new DecimalFormat("#,##0.##", new DecimalFormatSymbols(Locale.ENGLISH));
        return df.format(safe(val));
    }

    private String formatInstant(String iso, boolean includeTime) {
        if (iso == null || iso.isBlank()) return "-";
        try {
            Instant inst = Instant.parse(iso);
            return (includeTime ? DATE_TIME_FMT : DATE_FMT).format(inst);
        } catch (Exception ex) {
            return iso;
        }
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, Math.max(0, max - 2)) + "..";
    }

    /**
     * Minimal PDF 1.4 page/stream assembler supporting Helvetica (F1) and Helvetica-Bold (F2).
     */
    private static class PdfBuilder {
        private final List<StringBuilder> pageStreams = new ArrayList<>();
        private StringBuilder current;
        float y;

        PdfBuilder() {
            newPage();
        }

        void newPage() {
            current = new StringBuilder();
            pageStreams.add(current);
            y = TOP_START;
        }

        boolean hasSpace(float neededHeight) {
            return (y - neededHeight) >= BOTTOM_MARGIN;
        }

        void ensureSpace(float neededHeight) {
            if (!hasSpace(neededHeight)) {
                newPage();
            }
        }

        void drawSectionTitle(String title) {
            drawText("F2", 10.5f, MARGIN_X, y - 12f, title, 0.106f, 0.263f, 0.196f);
            drawRectFill(MARGIN_X, y - 16f, CONTENT_WIDTH, 1f, 0.78f, 0.85f, 0.80f);
            y -= 21f;
        }

        void drawTableHeader(String[] headers, float[] cols) {
            drawRectFill(MARGIN_X, y - HEADER_ROW_HEIGHT, CONTENT_WIDTH, HEADER_ROW_HEIGHT, 0.106f, 0.263f, 0.196f);
            for (int i = 0; i < headers.length; i++) {
                drawText("F2", 8f, cols[i], y - 13f, headers[i], 1f, 1f, 1f);
            }
            y -= HEADER_ROW_HEIGHT;
        }

        void drawTableRow(String[] values, float[] cols, boolean shaded) {
            if (shaded) {
                drawRectFill(MARGIN_X, y - ROW_HEIGHT, CONTENT_WIDTH, ROW_HEIGHT, 0.965f, 0.976f, 0.965f);
            } else {
                drawRectFill(MARGIN_X, y - ROW_HEIGHT, CONTENT_WIDTH, ROW_HEIGHT, 1f, 1f, 1f);
            }
            drawRectFill(MARGIN_X, y - ROW_HEIGHT, CONTENT_WIDTH, 0.5f, 0.88f, 0.91f, 0.89f);
            for (int i = 0; i < values.length; i++) {
                drawText("F1", 7.8f, cols[i], y - 12f, values[i], 0.15f, 0.15f, 0.15f);
            }
            y -= ROW_HEIGHT;
        }

        void drawTotalRow(String[] values, float[] cols) {
            drawRectFill(MARGIN_X, y - HEADER_ROW_HEIGHT, CONTENT_WIDTH, HEADER_ROW_HEIGHT, 0.92f, 0.95f, 0.92f);
            drawRectFill(MARGIN_X, y - HEADER_ROW_HEIGHT, CONTENT_WIDTH, 1f, 0.106f, 0.263f, 0.196f);
            for (int i = 0; i < values.length; i++) {
                drawText("F2", 8f, cols[i], y - 13f, values[i], 0.106f, 0.263f, 0.196f);
            }
            y -= HEADER_ROW_HEIGHT;
        }

        void drawRectFill(float x, float rectY, float w, float h, float r, float g, float b) {
            current.append(String.format(Locale.US,
                    "q %.3f %.3f %.3f rg %.2f %.2f %.2f %.2f re f Q\n",
                    r, g, b, x, rectY, w, h));
        }

        void drawRectFillStroke(float x, float rectY, float w, float h,
                                float fr, float fg, float fb, float sr, float sg, float sb) {
            current.append(String.format(Locale.US,
                    "q %.3f %.3f %.3f rg %.3f %.3f %.3f RG 0.7 w %.2f %.2f %.2f %.2f re B Q\n",
                    fr, fg, fb, sr, sg, sb, x, rectY, w, h));
        }

        void drawText(String font, float size, float x, float textY, String text, float r, float g, float b) {
            current.append(String.format(Locale.US,
                    "BT /%s %.1f Tf %.3f %.3f %.3f rg %.2f %.2f Td (%s) Tj ET\n",
                    font, size, r, g, b, x, textY, escapePdf(text)));
        }

        private String escapePdf(String s) {
            if (s == null) return "";
            return s.replace("\\", "\\\\")
                    .replace("(", "\\(")
                    .replace(")", "\\)")
                    .replaceAll("[^\\x20-\\x7E]", " ");
        }

        byte[] finish(String footerLeft) {
            int totalPages = pageStreams.size();
            for (int i = 0; i < totalPages; i++) {
                StringBuilder s = pageStreams.get(i);
                s.append(String.format(Locale.US,
                        "q 0.80 0.85 0.81 rg %.2f 36 %.2f 0.7 re f Q\n",
                        MARGIN_X, CONTENT_WIDTH));
                s.append(String.format(Locale.US,
                        "BT /F1 7.5 Tf 0.40 0.45 0.42 rg %.2f 24 Td (%s) Tj ET\n",
                        MARGIN_X, escapePdf(footerLeft)));
                String pageLabel = "Page " + (i + 1) + " of " + totalPages;
                s.append(String.format(Locale.US,
                        "BT /F2 7.5 Tf 0.106 0.263 0.196 rg %.2f 24 Td (%s) Tj ET\n",
                        PAGE_WIDTH - MARGIN_X - 52f, escapePdf(pageLabel)));
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            List<Integer> offsets = new ArrayList<>();
            offsets.add(0);

            writeAscii(out, "%PDF-1.4\n");

            // 1: Catalog
            offsets.add(out.size());
            writeAscii(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

            // 2: Pages
            StringBuilder kids = new StringBuilder();
            for (int i = 0; i < totalPages; i++) {
                kids.append(5 + (i * 2)).append(" 0 R ");
            }
            offsets.add(out.size());
            writeAscii(out, "2 0 obj\n<< /Type /Pages /Kids [ " + kids + "] /Count " + totalPages + " >>\nendobj\n");

            // 3: Helvetica
            offsets.add(out.size());
            writeAscii(out, "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

            // 4: Helvetica-Bold
            offsets.add(out.size());
            writeAscii(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n");

            int objNum = 5;
            for (StringBuilder stream : pageStreams) {
                int pageObj = objNum++;
                int contentObj = objNum++;
                byte[] streamBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);

                offsets.add(out.size());
                writeAscii(out, pageObj + " 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                        + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + contentObj + " 0 R >>\nendobj\n");

                offsets.add(out.size());
                writeAscii(out, contentObj + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
                out.writeBytes(streamBytes);
                writeAscii(out, "endstream\nendobj\n");
            }

            int xrefPos = out.size();
            writeAscii(out, "xref\n0 " + offsets.size() + "\n");
            writeAscii(out, "0000000000 65535 f \n");
            for (int i = 1; i < offsets.size(); i++) {
                writeAscii(out, String.format(Locale.US, "%010d 00000 n \n", offsets.get(i)));
            }
            writeAscii(out, "trailer\n<< /Size " + offsets.size() + " /Root 1 0 R >>\nstartxref\n" + xrefPos + "\n%%EOF\n");
            return out.toByteArray();
        }

        private static void writeAscii(ByteArrayOutputStream out, String text) {
            out.writeBytes(text.getBytes(StandardCharsets.ISO_8859_1));
        }
    }
}
