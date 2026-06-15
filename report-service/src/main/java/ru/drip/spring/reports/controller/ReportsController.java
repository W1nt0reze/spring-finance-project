package ru.drip.spring.reports.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.drip.spring.reports.dto.ReportFilter;
import ru.drip.spring.reports.dto.ReportResponse;
import ru.drip.spring.reports.service.ReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportsController {
    private final ReportService reportService;

    public ReportsController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public ReportResponse summary(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                                  @Valid ReportFilter filter) {
        return reportService.summary(authorization, filter);
    }

    @GetMapping("/by-category")
    public ReportResponse byCategory(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                                     @Valid ReportFilter filter) {
        return reportService.summary(authorization, filter);
    }

    @GetMapping("/by-member")
    public ReportResponse byMember(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                                   @Valid ReportFilter filter) {
        return reportService.summary(authorization, filter);
    }

    @GetMapping("/export")
    public ResponseEntity<String> export(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization,
                                         @Valid ReportFilter filter) {
        String csv = reportService.exportCsv(authorization, filter);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=finance-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
