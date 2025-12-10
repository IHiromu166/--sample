package com.construction.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Photo {
    private Long id;
    private Long projectId;
    private Long taskId;
    private Long dailyReportId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String mimeType;
    private PhotoType photoType;
    private String category;
    private String location;
    private String description;
    private String photographer;
    private LocalDateTime takenAt;
    private Long uploadedBy;
    private LocalDateTime createdAt;

    public enum PhotoType {
        BEFORE,
        DURING,
        AFTER,
        INSPECTION,
        RECORD
    }
}
