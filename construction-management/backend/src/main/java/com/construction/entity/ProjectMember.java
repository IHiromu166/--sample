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
public class ProjectMember {
    private Long id;
    private Long projectId;
    private Long userId;
    private String role;
    private LocalDateTime assignedAt;
}
