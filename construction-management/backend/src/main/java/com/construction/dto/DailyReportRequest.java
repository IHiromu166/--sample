package com.construction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyReportRequest {

    @NotNull(message = "Project ID is required")
    private Long projectId;

    @NotNull(message = "Report date is required")
    private LocalDate reportDate;

    private String weather;

    private BigDecimal temperature;

    @NotBlank(message = "Work content is required")
    private String workContent;

    private Integer workerCount;

    private BigDecimal workHours;

    private String notes;

    private String issues;

    private String status = "DRAFT";
}
