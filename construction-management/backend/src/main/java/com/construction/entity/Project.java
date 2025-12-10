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
public class Project {
    private Long id;
    private String projectName;
    private String client;
    private String location;
    private BigDecimal contractAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private String notes;
    private ProjectStatus status;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum ProjectStatus {
        PLANNING,
        IN_PROGRESS,
        COMPLETED,
        SUSPENDED
    }
}
