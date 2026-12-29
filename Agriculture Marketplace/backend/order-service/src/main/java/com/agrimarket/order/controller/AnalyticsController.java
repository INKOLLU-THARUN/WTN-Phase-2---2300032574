package com.agrimarket.order.controller;

import com.agrimarket.common.dto.ApiResponse;
import com.agrimarket.common.security.AuthenticatedUser;
import com.agrimarket.order.service.AnalyticsPdfGenerator;
import com.agrimarket.order.service.AnalyticsService;
import com.agrimarket.order.service.AnalyticsService.AnalyticsFilter;
import com.agrimarket.order.service.AnalyticsService.AnalyticsResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/orders/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics & Reports", description = "Role-based sales/spending analytics and filtered PDF reports")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final AnalyticsPdfGenerator pdfGenerator;

    @GetMapping
    public ApiResponse<AnalyticsResponse> getAnalytics(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "MONTHLY") String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String status) {
        AnalyticsFilter filter = AnalyticsFilter.builder()
                .period(period)
                .startDate(startDate)
                .endDate(endDate)
                .productId(productId)
                .status(status)
                .build();
        return ApiResponse.ok(analyticsService.computeAnalytics(user, filter));
    }

    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadPdf(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "MONTHLY") String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String status) {
        AnalyticsFilter filter = AnalyticsFilter.builder()
                .period(period)
                .startDate(startDate)
                .endDate(endDate)
                .productId(productId)
                .status(status)
                .build();
        AnalyticsResponse report = analyticsService.computeAnalytics(user, filter);
        byte[] pdfBytes = pdfGenerator.generatePdf(report, user.getFullName(), user.getEmail());
        String filename = "agribharat-" + user.getRole().toLowerCase() + "-report.pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(pdfBytes);
    }
}
