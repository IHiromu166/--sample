package com.construction.controller;

import com.construction.dto.DailyReportRequest;
import com.construction.entity.DailyReport;
import com.construction.service.DailyReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/daily-reports")
@RequiredArgsConstructor
public class DailyReportController {

    private final DailyReportService dailyReportService;

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<DailyReport>> getDailyReportsByProjectId(@PathVariable Long projectId) {
        return ResponseEntity.ok(dailyReportService.getDailyReportsByProjectId(projectId));
    }

    @GetMapping("/project/{projectId}/range")
    public ResponseEntity<List<DailyReport>> getDailyReportsByDateRange(
            @PathVariable Long projectId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dailyReportService.getDailyReportsByProjectIdAndDateRange(projectId, startDate, endDate));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DailyReport> getDailyReportById(@PathVariable Long id) {
        return ResponseEntity.ok(dailyReportService.getDailyReportById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'SITE_SUPERVISOR')")
    public ResponseEntity<DailyReport> createDailyReport(@Valid @RequestBody DailyReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(dailyReportService.createDailyReport(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER', 'SITE_SUPERVISOR')")
    public ResponseEntity<DailyReport> updateDailyReport(@PathVariable Long id, @Valid @RequestBody DailyReportRequest request) {
        return ResponseEntity.ok(dailyReportService.updateDailyReport(id, request));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Void> approveDailyReport(@PathVariable Long id) {
        dailyReportService.approveDailyReport(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROJECT_MANAGER')")
    public ResponseEntity<Void> deleteDailyReport(@PathVariable Long id) {
        dailyReportService.deleteDailyReport(id);
        return ResponseEntity.noContent().build();
    }
}
