package com.construction.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskRequest {

    @NotNull(message = "Project ID is required")
    private Long projectId;

    private Long parentTaskId;

    @NotBlank(message = "Task name is required")
    private String taskName;

    private String description;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @Min(value = 0, message = "Progress rate must be at least 0")
    @Max(value = 100, message = "Progress rate must not exceed 100")
    private Integer progressRate = 0;

    private Long assignedTo;

    private String contractor;

    private Boolean isMilestone = false;

    private Integer displayOrder = 0;
}
