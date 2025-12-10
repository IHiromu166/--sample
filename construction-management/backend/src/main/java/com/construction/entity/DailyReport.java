package com.construction.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyReport {
    private Long id;
    private Long projectId;
    private LocalDate reportDate;
    private String weather;
    private BigDecimal temperature;
    private String workContent;
    private Integer workerCount;
    private BigDecimal workHours;
    private String notes;
    private String issues;
    private ReportStatus status;
    private Long createdBy;
    private Long approvedBy;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum ReportStatus {
        DRAFT,
        SUBMITTED,
        APPROVED
    }
}
