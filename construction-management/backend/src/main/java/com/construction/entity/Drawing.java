package com.construction.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Drawing {
    private Long id;
    private Long projectId;
    private String drawingNumber;
    private String drawingName;
    private String drawingType;
    private Integer version;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String mimeType;
    private String description;
    private LocalDate createdDate;
    private LocalDate approvedDate;
    private Boolean isLatest;
    private Long uploadedBy;
    private LocalDateTime createdAt;
}
